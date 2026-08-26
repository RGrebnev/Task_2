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

@Feature("Логин пользователя")
public class LoginUserTest {
    User user;
    private final UserActions userActions = new UserActions();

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
    @DisplayName("Успешный логин пользователя")
    public void loginUser(){
        userActions.createNewUser(user);

        Response response = userActions.loginUser(user);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Логин несуществующего пользователя")
    public void loginWithNotExistedUser(){
        Response response = userActions.loginUser(user);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));;
    }

    @Test
    @DisplayName("Логин с неправильным паролем")
    public void loginWithWrongPassword(){
        userActions.createNewUser(user);
        user.setPassword("wrongPass_" + new Random().nextInt(10000));
        Response response = userActions.loginUser(user);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));;
    }

    @Test
    @DisplayName("Логин с неправильным емейлом")
    public void loginWithWrongEmail(){
        userActions.createNewUser(user);
        user.setEmail("wrongEmail" + new Random().nextInt(100000) + "@example.com");
        Response response = userActions.loginUser(user);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));;
    }
}
