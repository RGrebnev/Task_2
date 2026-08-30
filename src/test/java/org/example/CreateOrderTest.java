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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@Feature("Создание заказ")
public class CreateOrderTest {
    private final UserActions userActions = new UserActions();
    private final OrderActions orderActions = new OrderActions();
    User user;
    Order order;
    String ingredient = "61c0c5a71d1f82001bdaaa6d";
    String ingredientWrong = "61c0c5a71d1f82001bdaaa62";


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
    @DisplayName("Заказ с авторизацией")
    public void createOrderWithAuth() {
        userActions.createNewUser(user);
        String accessToken = userActions.loginUser(user).jsonPath().getString("accessToken");
        order.setIngredients(Arrays.asList(ingredient));

        Response response = orderActions.createOrder(order, accessToken);

        response.then().statusCode(200)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue())
                .body("order.owner", notNullValue());
    }

    @Test
    @DisplayName("Заказ без авторизации")
    public void createOrderWithoutAuth() {
        order.setIngredients(Arrays.asList(ingredient));

        Response response = orderActions.createOrder(order);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Заказ без ингредиентов")
    public void createOrderWithoutIngredients() {
        order.setIngredients(new ArrayList<>());

        Response response = orderActions.createOrder(order);

        response.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Заказ с неправильным ингредиентом")
    public void createOrderWithWrongIngredient() {
        order.setIngredients(Arrays.asList(ingredientWrong));

        Response response = orderActions.createOrder(order);

        response.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("One or more ids provided are incorrect"));
    }

}
