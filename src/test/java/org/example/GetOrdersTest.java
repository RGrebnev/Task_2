package org.example;

import io.qameta.allure.Feature;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.example.helpers.OrderActions;
import org.example.helpers.UserActions;
import org.example.pojo.Order;
import org.example.pojo.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@Feature("Получение заказов конкретного пользователя")
public class GetOrdersTest {
    User user;
    Order order;
    private final UserActions userActions = new UserActions();
    private final OrderActions orderActions = new OrderActions();

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru/";

        user = new User();
        user.setEmail("email" + new Random().nextInt(100000) + "@example.com");
        user.setPassword("pass_" + new Random().nextInt(10000));
        user.setName("name_" + new Random().nextInt(100000));

        order = new Order();
    }

    @AfterEach
    public void tearDown() {
        userActions.deleteUser(user);
    }

    @Test
    @DisplayName("Получить заказы с авторизацией")
    public void getOrdersWithAuth() {
        userActions.createNewUser(user);
        String accessToken = userActions.loginUser(user).jsonPath().getString("accessToken");

        Response response = orderActions.getOrders(accessToken);

        response.then().statusCode(200)
                .body("success", equalTo(true))
                .body("orders", notNullValue());
    }

    @Test
    @DisplayName("Получить заказы без авторизации")
    public void getOrdersWithoutAuth() {
       Response response = orderActions.getOrders("");

        response.then().statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }
}
