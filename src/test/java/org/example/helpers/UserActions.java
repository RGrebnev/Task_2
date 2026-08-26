package org.example.helpers;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.example.pojo.User;

import static io.restassured.RestAssured.given;

public class UserActions {
    private final String endpointCreateUser = "/api/auth/register";
    private final String endpointLoginUser = "/api/auth/login";
    private final String endpointUserData = "/api/auth/user";

    @Step("Создать пользователя")
    public Response createNewUser(User user) {
        return given()
                .header("Content-type", "application/json")
                .body(user)
                .when()
                .post(endpointCreateUser);
    }

    @Step("Авторизация пользователя")
    public Response loginUser(User user) {
        Response response = given()
                .header("Content-type", "application/json")
                .body(user)
                .when()
                .post(endpointLoginUser);
        return response;
    }

    @Step("Удалить пользователя")
    public void deleteUser(User user) {
        String accessToken = null;
        Response response = loginUser(user);
        if (response.getStatusCode() == 200) {
            accessToken = response.jsonPath().getString("accessToken");
            if(accessToken != null) {
                given()
                        .header("Content-type", "application/json")
                        .header("Authorization", accessToken)
                        .body(user)
                        .when()
                        .delete(endpointUserData)
                        .then().statusCode(202);
                System.out.println("Test user deleted");
            }
        }
    }
}
