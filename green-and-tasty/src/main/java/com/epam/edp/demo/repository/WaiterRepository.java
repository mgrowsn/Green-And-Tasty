package com.epam.edp.demo.repository;

import com.epam.edp.demo.model.Users;
import com.epam.edp.demo.model.Waiters;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class WaiterRepository {
    @Value("${Users-Table}")
    private String usersTable;
    @Value("${Waiters-Table}")
    private String waitersTable;

    private final DynamoDbEnhancedClient enhancedClient;


    public Optional<Waiters> findByEmail(String email) {
        DynamoDbTable<Waiters> waiterDynamoDbTable = enhancedClient
                .table(waitersTable, TableSchema.fromBean(Waiters.class));
        Key key = Key.builder()
                .partitionValue(email)
                .build();
        Waiters item = waiterDynamoDbTable.getItem(key);
        return Optional.ofNullable(item);
    }

    public void createUser(Waiters waiter) {
        DynamoDbTable<Waiters> waiterDynamoDbTable = enhancedClient
                .table(waitersTable, TableSchema.fromBean(Waiters.class));
        waiterDynamoDbTable.putItem(waiter);
    }

    public void updateUserToCustomer(Waiters waiter) {
        DynamoDbTable<Waiters> waiterDynamoDbTable = enhancedClient
                .table(waitersTable, TableSchema.fromBean(Waiters.class));
        waiterDynamoDbTable.deleteItem(waiter);
        DynamoDbTable<Users> usersDynamoDbTable = enhancedClient
                .table(usersTable, TableSchema.fromBean(Users.class));
        Key key = Key.builder().partitionValue(waiter.getEmail()).build();
        Users user = usersDynamoDbTable.getItem(key);
        if (user != null) {
            user.setRole("CUSTOMER");
            usersDynamoDbTable.updateItem(user);
        }
    }
}
