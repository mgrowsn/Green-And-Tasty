package com.epam.edp.demo.repository;

import com.epam.edp.demo.model.Orders;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

@Repository
@RequiredArgsConstructor
public class OrderRepository {

    @Value("${Orders-Table}")
    private String orderTable;

    private final DynamoDbEnhancedClient enhancedClient;

    public Orders save(Orders order) {
        DynamoDbTable<Orders> table = enhancedClient.table(orderTable, TableSchema.fromBean(Orders.class));
        table.putItem(order);
        return order;
    }
}