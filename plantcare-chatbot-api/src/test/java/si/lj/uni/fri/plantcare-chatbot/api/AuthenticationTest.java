package si.lj.uni.fri.plantcare_chatbot.api;

import org.mockito.Mock;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import static io.restassured.RestAssured.given;
import io.restassured.http.ContentType;

import si.lj.uni.fri.plantcare_chatbot.services.ChatsServiceImpl;

import org.eclipse.microprofile.jwt.JsonWebToken;

import java.util.UUID;
import java.time.OffsetDateTime;

@QuarkusTest
@Tag("authTests")
public class AuthenticationTest {
    
    private String testChatId = UUID.randomUUID().toString();

    @Test
    void testGetAllChatsUnauthorized() {
        given()
            .when()
            .get("/v1/users/chats")
        .then()
            .statusCode(401);
    }
    
    @Test
    void testCreateNewChatUnauthorized() {
        given()
            .when()
            .post("/v1/users/chats")
        .then()
            .statusCode(401);
    }
    
    @Test
    void testGetSingleChatUnauthorized() {
        given()
            .when()
            .get("/v1/users/chats/" + testChatId)
        .then()
            .statusCode(401);
    }
    
    @Test
    void testCreateNewMessageUnauthorized() {
        given()
        .contentType(ContentType.JSON)
        .accept("text/event-stream")
        .when()
            .post("/v1/users/chats/" + testChatId)
        .then()
            .statusCode(401);
    }
    
    @Test
    void testDeleteChatUnauthorized() {
        given()
            .when()
            .delete("/v1/users/chats/" + testChatId)
        .then()
            .statusCode(401);
    }
    
    @Test
    void testGetAllMessagesUnauthorized() {
        given()
            .when()
            .get("/v1/users/messages/" + testChatId)
        .then()
            .statusCode(401);
    }
}
