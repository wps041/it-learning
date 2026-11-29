package edu.course.itlearning;

import edu.course.itlearning.bootstrap.DemoDataInitializer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.UUID;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CommunityApiTest {
    @Autowired MockMvc mvc;
    @Autowired DemoDataInitializer demoData;
    private static final String SCHEMA = "test_" + UUID.randomUUID().toString().replace("-", "");
    private static final String URL = env("COURSE_DB_URL", "jdbc:postgresql://127.0.0.1:5432/it_learning");
    private static final String USER = env("COURSE_DB_USER", "it_learning_app");
    private static final String PASSWORD = env("COURSE_DB_PASSWORD", "");

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) throws SQLException {
        try (var connection = DriverManager.getConnection(URL, USER, PASSWORD);
             var statement = connection.createStatement()) {
            statement.execute("CREATE SCHEMA " + SCHEMA);
        }
        registry.add("spring.datasource.url", () -> URL + (URL.contains("?") ? "&" : "?") + "currentSchema=" + SCHEMA);
    }

    @AfterAll
    static void removeTestSchema() throws SQLException {
        try (var connection = DriverManager.getConnection(URL, USER, PASSWORD);
             var statement = connection.createStatement()) {
            statement.execute("DROP SCHEMA IF EXISTS " + SCHEMA + " CASCADE");
        }
    }

    private static String env(String name, String fallback) {
        return System.getenv().getOrDefault(name, fallback);
    }

    @Test
    void guestsCanBrowseButCannotPostOrDownload() throws Exception {
        mvc.perform(get("/api/boards")).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(1));
        mvc.perform(get("/api/posts").param("board", "1").param("q", "Spring"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].boardId").value(1));
        mvc.perform(get("/api/resources")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].content").doesNotExist());
        send(post("/api/posts"), null, "{\"boardId\":1,\"kind\":\"ARTICLE\",\"title\":\"测试文章\",\"body\":\"文章正文\"}")
                .andExpect(status().isUnauthorized());
        send(post("/api/resources/1/unlock"), null, "{}").andExpect(status().isUnauthorized());
        mvc.perform(get("/api/resources/1/file")).andExpect(status().isUnauthorized());
    }

    @Test
    void eachBoardHasPracticeContentAndStartupDoesNotDuplicateIt() throws Exception {
        demoData.run(null);

        for (int board = 1; board <= 4; board++) {
            String id = Integer.toString(board);
            mvc.perform(get("/api/posts").param("board", id).param("kind", "ARTICLE"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(3)));
            mvc.perform(get("/api/posts").param("board", id).param("kind", "QUESTION"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(2)));
            mvc.perform(get("/api/resources").param("board", id))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2));
        }
        mvc.perform(get("/api/posts").param("q", "联合索引没有生效"))
                .andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].answerCount").value(1));
    }

    @Test
    void articleAndAnswerEarnPointsAndUnlockOnlyChargesOnce() throws Exception {
        MockHttpSession session = register("redgreen");
        mvc.perform(get("/api/me").session(session)).andExpect(jsonPath("$.points").value(20));
        send(post("/api/posts"), session, "{\"boardId\":1,\"kind\":\"ARTICLE\",\"title\":\"测试文章\",\"body\":\"文章正文\"}")
                .andExpect(status().isCreated());
        send(post("/api/posts/2/answers"), session, "{\"body\":\"请检查事务传播行为\"}")
                .andExpect(status().isCreated());
        mvc.perform(get("/api/posts/2")).andExpect(jsonPath("$.answers[?(@.body == '请检查事务传播行为')]").isNotEmpty());
        mvc.perform(get("/api/me").session(session)).andExpect(jsonPath("$.points").value(35));
        mvc.perform(get("/api/resources/1/file").session(session)).andExpect(status().isForbidden());
        send(post("/api/resources/1/unlock"), session, "{}").andExpect(jsonPath("$.points").value(23));
        send(post("/api/resources/1/unlock"), session, "{}").andExpect(jsonPath("$.points").value(23));
        mvc.perform(get("/api/resources/1/file").session(session)).andExpect(status().isOk())
                .andExpect(header().exists("Content-Disposition"));
        mvc.perform(get("/api/points").session(session)).andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void failedOperationsAndQuestionsDoNotChangeBalance() throws Exception {
        MockHttpSession session = register("limits");
        send(post("/api/resources/3/unlock"), session, "{}").andExpect(status().isConflict());
        send(post("/api/posts/1/answers"), session, "{\"body\":\"这是一条无效解答\"}")
                .andExpect(status().isBadRequest());
        send(post("/api/posts"), session, "{\"boardId\":1,\"kind\":\"QUESTION\",\"title\":\"测试提问\",\"body\":\"问题正文\"}")
                .andExpect(status().isCreated());
        mvc.perform(get("/api/me").session(session)).andExpect(jsonPath("$.points").value(20));
        send(post("/api/auth/logout"), session, "{}").andExpect(status().isNoContent());
        send(post("/api/auth/login"), null, "{\"username\":\"limits\",\"password\":\"bad-password\"}")
                .andExpect(status().isUnauthorized());
        send(post("/api/auth/login"), null, "{\"username\":\"limits\",\"password\":\"test-pass-123\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.points").value(20));
    }

    private MockHttpSession register(String username) throws Exception {
        return (MockHttpSession) send(post("/api/auth/register"), null,
                "{\"username\":\"" + username + "\",\"displayName\":\"测试学员\",\"password\":\"test-pass-123\"}")
                .andExpect(status().isCreated()).andReturn().getRequest().getSession(false);
    }

    private ResultActions send(MockHttpServletRequestBuilder request, MockHttpSession session, String body) throws Exception {
        if (session != null) request.session(session);
        return mvc.perform(request.contentType(APPLICATION_JSON).content(body));
    }
}
