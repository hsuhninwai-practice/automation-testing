package com.example.demo.integration;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

/**
 * True end-to-end automation test: boots the full Spring context on a
 * random port, then drives it purely over HTTP like a real client would.
 * Run with: mvn verify
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ProductApiIntegrationTest {

    @LocalServerPort
    private int port;

    @BeforeEach
    void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
    }

    @Test
    void fullCrudLifecycle_worksEndToEnd() {
        // CREATE
        int id = given()
                .contentType(ContentType.JSON)
                .body("""
                        { "name": "Webcam", "price": 45000 }
                        """)
                .when()
                .post("/api/products")
                .then()
                .statusCode(201)
                .body("name", equalTo("Webcam"))
                .extract().path("id");

        // READ
        given()
                .when()
                .get("/api/products/{id}", id)
                .then()
                .statusCode(200)
                .body("name", equalTo("Webcam"))
                .body("price", equalTo(45000.0f));

        // UPDATE
        given()
                .contentType(ContentType.JSON)
                .body("""
                        { "name": "Webcam Pro", "price": 60000 }
                        """)
                .when()
                .put("/api/products/{id}", id)
                .then()
                .statusCode(200)
                .body("name", equalTo("Webcam Pro"));

        // LIST should contain it
        given()
                .when()
                .get("/api/products")
                .then()
                .statusCode(200)
                .body("name", hasItem("Webcam Pro"));

        // DELETE
        given()
                .when()
                .delete("/api/products/{id}", id)
                .then()
                .statusCode(204);

        // Confirm gone
        given()
                .when()
                .get("/api/products/{id}", id)
                .then()
                .statusCode(404);
    }

    @Test
    void create_withInvalidData_returns400() {
        given()
                .contentType(ContentType.JSON)
                .body("""
                        { "name": "", "price": -5 }
                        """)
                .when()
                .post("/api/products")
                .then()
                .statusCode(400);
    }
}
