package tests;

import io.restassured.RestAssured;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class PostApiTest {

    @BeforeClass
    public void setup() {
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";
    }

    // =========================================
    // GET ALL POSTS
    // =========================================
    @Test
    public void testGetAllPosts() {
        given()
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .header("Content-Type", containsString("application/json"))
            .time(lessThan(3000L))
            .body("size()", greaterThan(0));
    }

    // =========================================
    // GET SINGLE POST
    // =========================================
    @Test
    public void testGetSinglePost() {
        given()
        .when()
            .get("/posts/1")
        .then()
            .statusCode(200)
            .body("id", equalTo(1))
            .body("userId", instanceOf(Integer.class))
            .body("title", notNullValue())
            .body("body", notNullValue());
    }

    // =========================================
    // POST CREATE
    // =========================================
    @Test
    public void testCreatePost() {

        Map<String, Object> requestBody = new HashMap<String, Object>();
        requestBody.put("title", "API Test");
        requestBody.put("body", "This is a test post");
        requestBody.put("userId", 1);

        given()
            .contentType("application/json")
            .body(requestBody)
        .when()
            .post("/posts")
        .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("title", equalTo("API Test"))
            .body("userId", equalTo(1));
    }

    // =========================================
    // PUT UPDATE
    // =========================================
    @Test
    public void testUpdatePost() {

        Map<String, Object> updatedBody = new HashMap<String, Object>();
        updatedBody.put("id", 1);
        updatedBody.put("title", "Updated Title");
        updatedBody.put("body", "Updated Body");
        updatedBody.put("userId", 1);

        given()
            .contentType("application/json")
            .body(updatedBody)
        .when()
            .put("/posts/1")
        .then()
            .statusCode(200)
            .body("title", equalTo("Updated Title"))
            .body("body", equalTo("Updated Body"));
    }

    // =========================================
    // DELETE
    // =========================================
    @Test
    public void testDeletePost() {
        given()
        .when()
            .delete("/posts/1")
        .then()
            .statusCode(200);
    }

    // =========================================
    // ERROR HANDLING - Non-existent Post
    // =========================================
    @Test
    public void testGetNonExistentPost() {
        given()
        .when()
            .get("/posts/9999")
        .then()
            .statusCode(404);
    }

    // =========================================
    // ERROR HANDLING - Invalid Data
    // =========================================
    @Test
    public void testInvalidPostData() {
        given()
            .contentType("application/json")
            .body("invalid-json")
        .when()
            .post("/posts")
        .then()
            .statusCode(anyOf(is(400), is(500)));
    }

    // =========================================
    // EDGE CASE - Query Parameters
    // =========================================
    @Test
    public void testQueryParameters() {
        given()
            .queryParam("userId", 1)
        .when()
            .get("/posts")
        .then()
            .statusCode(200)
            .body("userId", everyItem(equalTo(1)));
    }
}