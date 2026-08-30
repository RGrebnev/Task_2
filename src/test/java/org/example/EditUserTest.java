package org.example;

import io.qameta.allure.Feature;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.example.helpers.UserActions;
import org.example.pojo.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.hamcrest.Matchers.equalTo;

@Feature("Изменение данных пользователя")
public class EditUserTest {
    private final UserActions userActions = new UserActions();
    User user;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru/";
        user = new User();
        user.setEmail("email" + new Random().nextInt(100000) + "@example.com");
        user.setPassword("pass_" + new Random().nextInt(10000));
        user.setName("name_" + new Random().nextInt(100000));
    }

    @AfterEach
    public void tearDown() {
        userActions.deleteUser(user);
    }

    @Test
    @DisplayName("Изменение имени пользователя")
    public void editUserName() {
        userActions.createNewUser(user);
        String accessToken = userActions.loginUser(user).jsonPath().getString("accessToken");
        String newName = "newName_" + new Random().nextInt(100000);

        Response response = userActions.editUserName(user, accessToken, newName);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Изменение емейла пользователя")
    public void editUserEmail() {
        userActions.createNewUser(user);
        String accessToken = userActions.loginUser(user).jsonPath().getString("accessToken");
        String newEmail = "newEmail" + new Random().nextInt(100000) + "@example.com";

        Response response = userActions.editUserEmail(user, accessToken, newEmail);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Изменение пароля пользователя")
    public void editUserPassword() {
        userActions.createNewUser(user);
        String accessToken = userActions.loginUser(user).jsonPath().getString("accessToken");
        String newPassword = "newPassword" + new Random().nextInt(100000);

        Response response = userActions.editUserPassword(user, accessToken, newPassword);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Изменение имени пользователя без авторизации")
    public void editUserNameWithoutAuth() {
        userActions.createNewUser(user);
        String newName = "newName_" + new Random().nextInt(100000);

        Response response = userActions.editUserName(user, "", newName);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Test
    @DisplayName("Изменение емейла пользователя без авторизации")
    public void editUserEmailWithoutAuth() {
        userActions.createNewUser(user);
        String newEmail = "newEmail" + new Random().nextInt(100000) + "@example.com";

        Response response = userActions.editUserEmail(user, "", newEmail);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Test
    @DisplayName("Изменение пароля пользователя без авторизации")
    public void editUserPasswordWithoutAuth() {
        userActions.createNewUser(user);
        String newPassword = "newPassword" + new Random().nextInt(100000);

        Response response = userActions.editUserPassword(user, "", newPassword);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }
}
