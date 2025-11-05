package com.epam.edp.demo.repository;

import com.epam.edp.demo.dto_response.PopularDishesResponse;
import com.epam.edp.demo.exception.UnprocessableException;
import com.epam.edp.demo.model.Dishes;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.ScanEnhancedRequest;

import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class GetPopularDishesRepository {
    private static final Logger log = LoggerFactory.getLogger(GetPopularDishesRepository.class);

    @Value("${Dishes-Table}")
    private String dishesTableName;

    private final DynamoDbEnhancedClient enhancedClient;




    public List<PopularDishesResponse> getPopularDishes() {
        try {
            log.info("Scanning popular dishes from DynamoDB");
            DynamoDbTable<Dishes> dishesTable = enhancedClient.table(dishesTableName, TableSchema.fromBean(Dishes.class));

            // No filter expression needed, we're sorting by saleCount
            ScanEnhancedRequest request = ScanEnhancedRequest.builder()// Limit to top 4 dishes
                    .build();

            List<PopularDishesResponse> popularDishes = new ArrayList<>();

            // Scan the table and sort by saleCount in descending order
            dishesTable.scan(request).items().stream()
                    .sorted((dish1, dish2) -> Integer.compare(Integer.parseInt(dish2.getSaleCount()), Integer.parseInt(dish1.getSaleCount()))) // Sorting in descending order
                    .limit(4).forEach(dish ->
                        popularDishes.add(new PopularDishesResponse(
                                dish.getDishName(),
                                dish.getPrice(),
                                dish.getWeight(),
                                dish.getImageUrl()))
                    );

            log.info("Found {} popular dishes", popularDishes.size());
            return popularDishes;
        } catch (Exception e) {
            throw new UnprocessableException(e.getMessage());
        }
    }

}
