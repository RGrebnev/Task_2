package org.example.helpers;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.example.pojo.Order;

import static io.restassured.RestAssured.given;

public class OrderActions {
    private final String endpointOrders = "/api/orders";

    @Step("Создание заказа с авторизацией")
    public Response createOrder(Order order, String accessToken) {
        return given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken)
                .body(order)
                .when()
                .post(endpointOrders);
    }

    @Step("Создание заказа без авторизации")
    public Response createOrder(Order order) {
        return given()
                .header("Content-type", "application/json")
                .body(order)
                .when()
                .post(endpointOrders);
    }

    @Step("Получение заказов")
    public Response getOrders(String accessToken) {
        return given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken)
                .when()
                .get(endpointOrders);
    }
}
