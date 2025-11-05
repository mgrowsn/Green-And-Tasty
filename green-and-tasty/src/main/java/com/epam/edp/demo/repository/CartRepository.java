package com.epam.edp.demo.repository;

import com.epam.edp.demo.model.Carts;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class CartRepository {

    @Value("${Carts-Table}")
    private String cartTable;

    private final DynamoDbEnhancedClient enhancedClient;

    public List<Carts> findByCustomerEmail(String customerEmail) {
        DynamoDbTable<Carts> table = enhancedClient.table(cartTable, TableSchema.fromBean(Carts.class));

        // Query by partition key (customerEmail)
        QueryConditional queryConditional = QueryConditional
                .keyEqualTo(Key.builder().partitionValue(customerEmail).build());

        return table.query(queryConditional)
                .items()
                .stream() // Convert to a stream first
                .toList();
    }

    public Optional<Carts> findByCustomerEmailAndReservationId(String customerEmail, String reservationId) {
        List<Carts> carts = findByCustomerEmail(customerEmail);

        return carts.stream()
                .filter(cart -> cart.getReservationId().equals(reservationId))
                .findFirst();
    }

    public void save(Carts cart) {
        DynamoDbTable<Carts> table = enhancedClient.table(cartTable, TableSchema.fromBean(Carts.class));
        table.putItem(cart);
    }

    public void delete(Carts cart) {
        DynamoDbTable<Carts> table = enhancedClient.table(cartTable, TableSchema.fromBean(Carts.class));

        Key key = Key.builder()
                .partitionValue(cart.getCustomerEmail())
                .sortValue(cart.getOrderId())
                .build();

        table.deleteItem(key);
    }
}