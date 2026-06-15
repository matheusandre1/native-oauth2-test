package io.example;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;

import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@QuarkusTest
public class SimpleIT {

    @Test
    public void testHello() {
        given().when().get("/test").then().statusCode(200).body().isEqualTo("Test");
    }
}
