package com.example.transaction;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;


@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class PurchaseResourceTest {

    @Test
    @Order(1)
    void purchaseSucceedsWhenFundsAreSufficient() {
        given()
                .when().post("/api/purchase/1/1")
                .then()
                .statusCode(200)
                .body(is("Purchase successful"));
    }

    @Test
    @Order(2)
    void purchaseRollsBackWhenFundsAreInsufficient() {
       
        given()
                .when().post("/api/purchase/1/2")
                .then()
                .statusCode(400)
                .body(is("Insufficient funds for the purchase"));
    }
}
