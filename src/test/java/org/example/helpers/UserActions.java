package org.example.helpers;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.example.pojo.User;

import java.util.Random;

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
        return given()
                .header("Content-type", "application/json")
                .body(user)
                .when()
                .post(endpointLoginUser);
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

    @Step("Изменение емейл пользователя")
    public Response editUserEmail(User user, String accessToken, String newEmail) {
        String editData = "{ \"email\": \"" + newEmail + "\" }";
        Response response = editUser(user, accessToken, editData);
        if (response.getStatusCode() == 200) {
            user.setEmail(newEmail);
        }
        return response;
    }

    @Step("Изменение имени пользователя")
    public Response editUserName(User user, String accessToken, String newName) {
        String editData = "{ \"name\": \"" + newName + "\" }";
        Response response = editUser(user, accessToken, editData);
        if (response.getStatusCode() == 200) {
            user.setName(newName);
        }
        return response;
    }

    @Step("Изменение пароля пользователя")
    public Response editUserPassword(User user, String accessToken, String newPassword) {
        String editData = "{ \"password\": \"" + newPassword + "\" }";
        Response response = editUser(user, accessToken, editData);
        if (response.getStatusCode() == 200) {
            user.setPassword(newPassword);
        }
        return response;
    }

    public Response editUser(User user, String accessToken, String data) {
        return given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken)
                .body(data)
                .when()
                .patch(endpointUserData);
    }


}
