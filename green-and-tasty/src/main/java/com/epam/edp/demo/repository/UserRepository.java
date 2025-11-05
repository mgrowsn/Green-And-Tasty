package com.epam.edp.demo.repository;


import com.epam.edp.demo.model.Users;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UserRepository {

    @Value("${Users-Table}")
    private String usersTable;
    private final DynamoDbEnhancedClient enhancedClient;


    public Optional<Users> findByEmail(String email)
    {
        DynamoDbTable<Users> usersDynamoDbTable = enhancedClient
                .table(usersTable, TableSchema.fromBean(Users.class));
        Key key = Key.builder()
                .partitionValue(email)
                .build();
        Users item = usersDynamoDbTable.getItem(key);
        return Optional.ofNullable(item);
    }

    public void createUser(Users user) {
        DynamoDbTable<Users> usersDynamoDbTable = enhancedClient
                .table(usersTable, TableSchema.fromBean(Users.class));
        usersDynamoDbTable.putItem(user);
    }
}
