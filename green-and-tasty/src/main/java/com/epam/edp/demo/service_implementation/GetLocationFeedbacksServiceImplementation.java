package com.epam.edp.demo.service_implementation;

import com.epam.edp.demo.dto_response.FeedbackPageResponse;
import com.epam.edp.demo.dto_response.FeedbackResponse;
import com.epam.edp.demo.model.Feedbacks;
import com.epam.edp.demo.repository.GetLocationFeedbackRepository;
import com.epam.edp.demo.repository.UserRepository;
import com.epam.edp.demo.service.GetLocationFeedbacksService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

@Service
public class GetLocationFeedbacksServiceImplementation implements GetLocationFeedbacksService {

    private static final Logger log = LoggerFactory.getLogger(GetLocationFeedbacksServiceImplementation.class);
    private final GetLocationFeedbackRepository feedbackRepository;
    private final UserRepository userRepository;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("date", "rate");

    public GetLocationFeedbacksServiceImplementation(GetLocationFeedbackRepository feedbackRepository, UserRepository userRepository) {
        this.feedbackRepository = feedbackRepository;
        this.userRepository = userRepository; // Assuming userRepository is not used in this implementation
    }

    public FeedbackPageResponse getFeedbackByLocationAndType(String locationId, String type, int page, int size, List<String> sort) {
        validateInput(locationId, type, page, size, sort);

        long totalElements = feedbackRepository.countFeedbackByLocationAndType(locationId, type);

        if (totalElements == -1) throw new IllegalStateException("Location does not exist");
        if (totalElements == -2) throw new IllegalStateException("Feedback Type Invalid");

        List<Feedbacks> allFeedbacks = feedbackRepository.getFeedbackByLocationAndType(locationId, type);
        List<Feedbacks> sorted = applySorting(allFeedbacks, sort, this::feedbackComparatorProvider);
        List<Feedbacks> paginated = applyPagination(sorted, page, size);

        List<FeedbackResponse> content = paginated.stream().map(this::mapToResponse).toList();

        FeedbackPageResponse response = new FeedbackPageResponse();
        response.setContent(content);
        response.setTotalElements(totalElements);
        response.setTotalPages((int) Math.ceil((double) totalElements / size));
        response.setSize(size);
        response.setNumber(page);
        response.setNumberOfElements(content.size());
        response.setFirst(page == 0);
        response.setLast((long) (page + 1) * size >= totalElements);
        response.setEmpty(content.isEmpty());
        response.setSort(sort);

        return response;
    }

    private <T> List<T> applySorting(List<T> list, List<String> sort, Function<String, Comparator<T>> provider) {
        if (sort == null || sort.isEmpty()) return list;

        String field = sort.get(0).toLowerCase();
        String direction = sort.size() == 2 ? sort.get(1).toLowerCase() : "asc";

        Comparator<T> comparator = provider.apply(field);
        if (comparator == null) return list;

        if (direction.equals("desc")) comparator = comparator.reversed();

        return list.stream().sorted(comparator).toList();
    }


    private void validateInput(String locationId, String type, int page, int size, List<String> sort) {
        if (locationId == null || locationId.isBlank()) {
            throw new IllegalArgumentException("Location ID is required");
        }
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Feedback type is required");
        }
        if (page < 0) {
            throw new IllegalArgumentException("Page cannot be less than 0");
        }
        if (size < 0) {
            throw new IllegalArgumentException("Size cannot be less than 0");
        }

        if (sort != null && !sort.isEmpty()) {
            if (sort.size() > 2 || !ALLOWED_SORT_FIELDS.contains(sort.get(0).toLowerCase())) {
                throw new IllegalArgumentException("Invalid sort field. Allowed fields: " + ALLOWED_SORT_FIELDS);
            }
            if (sort.size() == 2 && !(sort.get(1).equalsIgnoreCase("asc") || sort.get(1).equalsIgnoreCase("desc"))) {
                throw new IllegalArgumentException("Sort direction must be 'asc' or 'desc'");
            }
        }
    }

    private FeedbackResponse mapToResponse(Feedbacks f) {
        FeedbackResponse r = new FeedbackResponse();
        r.setId(f.getFeedbackId());
        r.setRate(f.getRating());
        r.setComment(f.getComment());
        r.setUserName(userRepository.findByEmail(f.getCustomerEmail()).orElseThrow().getUsername());
//      Hard code Image uRL baad m bharna hai
        r.setUserAvatarUrl("https://example.com/avatar.png");
        r.setDate(f.getDate());
        r.setType(f.getType());
        r.setLocationId(f.getLocationId());
        return r;
    }

    private List<Feedbacks> applyPagination(List<Feedbacks> list, int page, int size) {
        int from = page * size;
        int to = Math.min(from + size, list.size());
        return from >= list.size() ? List.of() : list.subList(from, to);
    }

    private Comparator<Feedbacks> feedbackComparatorProvider(String field) {
        return switch (field) {
            case "date" -> Comparator.comparing(f -> {
                try {
                    return LocalDateTime.parse(f.getDate(), DateTimeFormatter.ISO_DATE_TIME);
                } catch (DateTimeParseException e) {
                    log.warn("Invalid date: {}", f.getDate());
                    return LocalDateTime.MIN;
                }
            });
            case "rate" -> Comparator.comparing(f -> {
                try {
                    return Integer.parseInt(f.getRating());
                } catch (NumberFormatException e) {
                    log.warn("Invalid rate: {}", f.getRating());
                    return 0;
                }
            });
            default -> null;
        };
    }
}
