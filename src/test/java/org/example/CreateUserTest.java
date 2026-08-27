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

@Feature("Создание пользователя")
public class CreateUserTest {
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
    @DisplayName("Создание нового пользователя")
    public void createNewUser(){
        Response response = userActions.createNewUser(user);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Test
    @DisplayName("Создание нового пользователя с уже существующим логином")
    public void createNewUserWithExistedLogin(){
        Response responseFirst = userActions.createNewUser(user);
        responseFirst.then()
                .statusCode(200);

        Response responseSecond = userActions.createNewUser(user);
        responseSecond.then().assertThat()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Создание нового пользователя без указания имени")
    public void createNewUserWithoutLogin(){
        user.setName(null);

        Response response = userActions.createNewUser(user);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
        @DisplayName("Создание нового пользователя без указания пароля")
    public void createNewUserWithoutPassword(){
        user.setPassword(null);

        Response response = userActions.createNewUser(user);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание нового пользователя без указания емейла")
    public void createNewUserWithoutEmail(){
        user.setEmail(null);

        Response response = userActions.createNewUser(user);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }

}
