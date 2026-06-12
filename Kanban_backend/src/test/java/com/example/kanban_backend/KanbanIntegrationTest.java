package com.example.kanban_backend;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
class KanbanIntegrationTest {

    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    private String tokenUserA;
    private String tokenUserB;
    private Long userAId;
    private Long userBId;
    private Long workspaceId;
    private Long boardId;
    private Long listTodoId;
    private Long listDoneId;
    private Long cardId;
    private Long labelId;

    @BeforeAll
    void setupUsersAndWorkspace() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        String emailA = "a" + suffix + "@test.local";
        String emailB = "b" + suffix + "@test.local";

        register(emailA, "password123", "User A");
        register(emailB, "password123", "User B");
        tokenUserA = login(emailA, "password123");
        tokenUserB = login(emailB, "password123");

        userAId = fetchMeId(tokenUserA);
        userBId = fetchMeId(tokenUserB);

        String wsBody = """
                {"name":"WS Test"}
                """;
        MvcResult ws = mockMvc.perform(post("/api/workspaces")
                        .header("Authorization", bearer(tokenUserA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(wsBody))
                .andExpect(status().isOk())
                .andReturn();
        workspaceId = objectMapper.readTree(ws.getResponse().getContentAsString()).get("id").asLong();

        String invite = """
                {"email":"%s","role":"MEMBER"}
                """.formatted(emailB);
        mockMvc.perform(post("/api/workspaces/" + workspaceId + "/members")
                        .header("Authorization", bearer(tokenUserA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invite))
                .andExpect(status().isOk());

        String boardBody = """
                {"name":"Board 1","description":"d"}
                """;
        MvcResult br = mockMvc.perform(post("/api/workspaces/" + workspaceId + "/boards")
                        .header("Authorization", bearer(tokenUserA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(boardBody))
                .andExpect(status().isOk())
                .andReturn();
        boardId = objectMapper.readTree(br.getResponse().getContentAsString()).get("id").asLong();

        MvcResult l1 = mockMvc.perform(post("/api/boards/" + boardId + "/lists")
                        .header("Authorization", bearer(tokenUserA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Todo\"}"))
                .andExpect(status().isOk())
                .andReturn();
        listTodoId = objectMapper.readTree(l1.getResponse().getContentAsString()).get("id").asLong();

        MvcResult l2 = mockMvc.perform(post("/api/boards/" + boardId + "/lists")
                        .header("Authorization", bearer(tokenUserA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Done\"}"))
                .andExpect(status().isOk())
                .andReturn();
        listDoneId = objectMapper.readTree(l2.getResponse().getContentAsString()).get("id").asLong();

        MvcResult cardRes = mockMvc.perform(post("/api/lists/" + listTodoId + "/cards")
                        .header("Authorization", bearer(tokenUserB))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Task 1\",\"description\":\"desc\"}"))
                .andExpect(status().isOk())
                .andReturn();
        cardId = objectMapper.readTree(cardRes.getResponse().getContentAsString()).get("id").asLong();

        MvcResult labelRes = mockMvc.perform(post("/api/boards/" + boardId + "/labels")
                        .header("Authorization", bearer(tokenUserA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"bug\",\"color\":\"#f00\"}"))
                .andExpect(status().isOk())
                .andReturn();
        labelId = objectMapper.readTree(labelRes.getResponse().getContentAsString()).get("id").asLong();
    }

    @Test
    @Order(1)
    void moveCard_betweenLists_updatesListId() throws Exception {
        String body = """
                {"targetListId":%d,"beforeCardId":null,"afterCardId":null}
                """.formatted(listDoneId);
        mockMvc.perform(patch("/api/boards/" + boardId + "/cards/" + cardId + "/move")
                        .header("Authorization", bearer(tokenUserA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.listId").value(listDoneId));
    }

    @Test
    @Order(2)
    void reorderCard_withinSameList() throws Exception {
        MvcResult c2 = mockMvc.perform(post("/api/lists/" + listDoneId + "/cards")
                        .header("Authorization", bearer(tokenUserA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Task 2\"}"))
                .andExpect(status().isOk())
                .andReturn();
        long secondId = objectMapper.readTree(c2.getResponse().getContentAsString()).get("id").asLong();

        String moveFirstBeforeSecond = """
                {"targetListId":%d,"beforeCardId":%d,"afterCardId":null}
                """.formatted(listDoneId, secondId);
        mockMvc.perform(patch("/api/boards/" + boardId + "/cards/" + cardId + "/move")
                        .header("Authorization", bearer(tokenUserA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(moveFirstBeforeSecond))
                .andExpect(status().isOk());
    }

    @Test
    @Order(3)
    void updateAssignees_requiresWorkspaceMember() throws Exception {
        String body = "{\"userIds\":[" + userAId + "," + userBId + "]}";
        mockMvc.perform(put("/api/cards/" + cardId + "/assignees")
                        .header("Authorization", bearer(tokenUserA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assigneeUserIds.size()").value(2));
    }

    @Test
    @Order(4)
    void nonMember_cannotAccessBoard() throws Exception {
        String suffix = UUID.randomUUID().toString().substring(0, 8);
        register("outsider" + suffix + "@test.local", "password123", "Out");
        String outsiderToken = login("outsider" + suffix + "@test.local", "password123");

        mockMvc.perform(get("/api/boards/" + boardId)
                        .header("Authorization", bearer(outsiderToken)))
                .andExpect(status().isForbidden());
    }

    @Test
    @Order(5)
    void member_canCreateCard_afterInvite() throws Exception {
        mockMvc.perform(post("/api/lists/" + listTodoId + "/cards")
                        .header("Authorization", bearer(tokenUserB))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Member card\"}"))
                .andExpect(status().isOk());
    }

    @Test
    @Order(6)
    void activityLog_recordsAfterComment() throws Exception {
        mockMvc.perform(post("/api/cards/" + cardId + "/comments")
                        .header("Authorization", bearer(tokenUserA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"body\":\"hello\"}"))
                .andExpect(status().isOk());

        String content = mockMvc.perform(get("/api/boards/" + boardId + "/activities")
                        .header("Authorization", bearer(tokenUserA)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode root = objectMapper.readTree(content);
        assertThat(root.has("content")).isTrue();
        assertThat(root.get("content").size()).isGreaterThan(0);
    }

    @Test
    @Order(7)
    void filterCards_byLabelAssigneeAndKeyword() throws Exception {
        mockMvc.perform(post("/api/cards/" + cardId + "/labels/" + labelId)
                        .header("Authorization", bearer(tokenUserA)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/boards/" + boardId + "/cards?labelId=" + labelId)
                        .header("Authorization", bearer(tokenUserA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].labelIds[0]").value(labelId));

        mockMvc.perform(get("/api/boards/" + boardId + "/cards?assigneeId=" + userAId)
                        .header("Authorization", bearer(tokenUserA)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/boards/" + boardId + "/cards?q=Task")
                        .header("Authorization", bearer(tokenUserA)))
                .andExpect(status().isOk());
    }

    @Test
    @Order(8)
    void dashboardStats_returnsWeeklyRows() throws Exception {
        mockMvc.perform(patch("/api/cards/" + cardId)
                        .header("Authorization", bearer(tokenUserA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Done task\",\"description\":null,\"dueDate\":null,\"status\":\"DONE\"}"))
                .andExpect(status().isOk());

        Instant from = Instant.now().minusSeconds(60L * 60 * 24 * 30);
        Instant to = Instant.now().plusSeconds(60);

        mockMvc.perform(get("/api/boards/" + boardId + "/stats")
                        .param("from", from.toString())
                        .param("to", to.toString())
                        .header("Authorization", bearer(tokenUserA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completedCardsByWeekAndUser").isArray());
    }

    private void register(String email, String password, String displayName) throws Exception {
        String body = """
                {"email":"%s","password":"%s","displayName":"%s"}
                """.formatted(email, password, displayName);
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());
    }

    private String login(String email, String password) throws Exception {
        String body = """
                {"email":"%s","password":"%s"}
                """.formatted(email, password);
        MvcResult r = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(r.getResponse().getContentAsString()).get("token").asText();
    }

    private Long fetchMeId(String token) throws Exception {
        MvcResult r = mockMvc.perform(get("/api/me")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(r.getResponse().getContentAsString()).get("id").asLong();
    }

    private static String bearer(String token) {
        return "Bearer " + token;
    }
}
