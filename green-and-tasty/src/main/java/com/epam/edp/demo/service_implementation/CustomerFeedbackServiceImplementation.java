package com.epam.edp.demo.service_implementation;

import com.epam.edp.demo.dto_request.CustomerFeedbackRequest;
import com.epam.edp.demo.dto_response.CustomerFeedbackResponse;
import com.epam.edp.demo.exception.*;
import com.epam.edp.demo.model.Feedbacks;
import com.epam.edp.demo.model.Reservations;
import com.epam.edp.demo.repository.CustomerFeedbackRepository;
import com.epam.edp.demo.service.CustomerFeedbackService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerFeedbackServiceImplementation implements CustomerFeedbackService {

    private final CustomerFeedbackRepository customerFeedbackRepository;
    private static final Logger log = LoggerFactory.getLogger(CustomerFeedbackServiceImplementation.class);

    private static final String FEEDBACK_EXISTS = "Feedback already exists";

    public String createFeedback(CustomerFeedbackRequest request, String customerEmail) {
        validation(request, customerEmail);
        Reservations reservation = customerFeedbackRepository.checkForReservation(request, customerEmail, "create");

        if (reservation == null) {
            throw new ResourceNotFoundException("This Reservation does not exist :(");
        }

        if (!reservation.getCustomerEmail().equals(customerEmail)) {
            throw new UnauthorizedException("You are Not Allowed to Add Feedback TO this Reservation :(");
        }

        String serviceFeedback = null;
        String cuisineFeedback = null;

        if (shouldAddFeedback(request.getServiceRating(), request.getServiceComment())) {
            Feedbacks feedback = buildFeedback(request.getServiceComment(), request.getServiceRating(), reservation, "SERVICE_EXPERIENCE");
            serviceFeedback = customerFeedbackRepository.createFeedback(feedback);
        }

        if (shouldAddFeedback(request.getCuisineRating(), request.getCuisineComment())) {
            Feedbacks feedback = buildFeedback(request.getCuisineComment(), request.getCuisineRating(), reservation, "CUISINE_EXPERIENCE");
            cuisineFeedback = customerFeedbackRepository.createFeedback(feedback);
        }

        if (serviceFeedback == null && cuisineFeedback == null) {
            throw new BadRequestException("No Feedback found :(");
        }

        int countExists = 0;
        if (FEEDBACK_EXISTS.equals(serviceFeedback)) countExists++;
        if (FEEDBACK_EXISTS.equals(cuisineFeedback)) countExists++;

        if (countExists == 2) {
            throw new ConflictException("Feedback already given!");
        } else if (countExists == 1) {
            return FEEDBACK_EXISTS.equals(serviceFeedback)
                    ? "Cuisine Feedback added Successfully!"
                    : "Service Feedback added Successfully!";
        }

        return "Feedback Added Successfully";
    }

    public String updateFeedback(CustomerFeedbackRequest request, String customerEmail) {
        log.info("Updating feedback for customer: {}", customerEmail);
        validation(request, customerEmail);

        Reservations reservation = customerFeedbackRepository.checkForReservation(request, customerEmail, "update");

        if (reservation == null) {
            throw new ResourceNotFoundException("This Reservation does not exist :(");
        }

        if (!reservation.getCustomerEmail().equals(customerEmail)) {
            throw new UnauthorizedException("You are Not Allowed to Add Feedback TO this Reservation :(");
        }

        boolean updated = false;

        if (shouldAddFeedback(request.getServiceRating(), request.getServiceComment())) {
            Feedbacks feedback = buildFeedback(request.getServiceComment(), request.getServiceRating(), reservation, "SERVICE_EXPERIENCE");
            customerFeedbackRepository.updateTheFeedback(feedback);
            updated = true;
        }

        if (shouldAddFeedback(request.getCuisineRating(), request.getCuisineComment())) {
            Feedbacks feedback = buildFeedback(request.getCuisineComment(), request.getCuisineRating(), reservation, "CUISINE_EXPERIENCE");
            customerFeedbackRepository.updateTheFeedback(feedback);
            updated = true;
        }

        if (!updated) {
            throw new BadRequestException("No Feedback Update found :(");
        }

        return "Feedback updated successfully";
    }

    public List<CustomerFeedbackResponse> getFeedbacks(String reservationId, String customerEmail) {
        if (!customerFeedbackRepository.checkReservationForEmail(reservationId, customerEmail)) {
            throw new UnauthorizedException("You cannot access this feedback for a reservation :(");
        }

        List<Feedbacks> list = customerFeedbackRepository.getAllReservations(reservationId);
        List<CustomerFeedbackResponse> feedbacks = new ArrayList<>();

        for (Feedbacks i : list) {
            feedbacks.add(new CustomerFeedbackResponse(
                    i.getFeedbackId(),
                    i.getReservationId(),
                    i.getRating(),
                    i.getComment(),
                    i.getCustomerEmail(),
                    i.getWaiterEmail(),
                    i.getType()
            ));
        }

        return feedbacks;
    }

    private Feedbacks buildFeedback(String comment, String rating, Reservations reservation, String type) {
        return new Feedbacks(
                UUID.randomUUID().toString(),
                comment,
                reservation.getCustomerEmail(),
                LocalDate.now().toString(),
                reservation.getLocationId(),
                rating,
                reservation.getReservationId(),
                type,
                reservation.getWaiterEmail()
        );
    }

    private boolean shouldAddFeedback(String rating, String comment) {
        return rating != null && !rating.trim().isEmpty() &&
                comment != null && !comment.trim().isEmpty();
    }

    public void validation(CustomerFeedbackRequest request, String customerEmail) {
        if (customerEmail == null) {
            throw new UnauthorizedException("User is Not Authorized!");
        }

        if (isNullOrEmpty(request.getReservationId())) {
            throw new BadRequestException("Reservation cannot be null!");
        }

        boolean hasServiceRating = isValidRating(request.getServiceRating());
        boolean hasCuisineRating = isValidRating(request.getCuisineRating());
        boolean hasServiceComment = isNonEmpty(request.getServiceComment());
        boolean hasCuisineComment = isNonEmpty(request.getCuisineComment());

        // At least one rating required
        if (!hasServiceRating && !hasCuisineRating) {
            throw new BadRequestException("Provide at least one customer rating!");
        }

        // At least one comment required
        if (hasServiceRating && !hasServiceComment) {
            throw new BadRequestException("Provide Service Experience Comment: Only rating not allowed!");
        }

        if (hasCuisineRating && !hasCuisineComment) {
            throw new BadRequestException("Provide Culinary Experience Comment: Only rating not allowed!");
        }


        // Validate rating ranges
        validateRatingRange(request.getServiceRating(), "Service");
        validateRatingRange(request.getCuisineRating(), "Cuisine");
    }

    private boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    private boolean isNonEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private boolean isValidRating(String rating) {
        return isNonEmpty(rating);
    }

    private void validateRatingRange(String ratingStr, String type) {
        if (isNonEmpty(ratingStr)) {
            try {
                double rating = Double.parseDouble(ratingStr);
                if (rating < 0 || rating > 5) {
                    throw new UnprocessableException(type + " Rating must be between 0 and 5!");
                }
            } catch (NumberFormatException e) {
                throw new BadRequestException(type + " Rating is not a valid number!");
            }
        }
    }

}
