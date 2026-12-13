package com.gamelog;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class GameLogFlowTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullCatalogBacklogReviewListAndDiaryFlow() throws Exception {
        // 1. Cadastrar jogo manualmente
        String gameJson = """
                {
                  "title": "Chrono Trigger",
                  "releaseYear": 1995,
                  "genres": "RPG",
                  "platforms": "SNES, PC"
                }
                """;
        MvcResult gameRes = mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(gameJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title", is("Chrono Trigger")))
                .andReturn();
        long gameId = objectMapper.readTree(gameRes.getResponse().getContentAsString()).get("id").asLong();

        // 2. Adicionar ao backlog e atualizar status
        MvcResult backlogRes = mockMvc.perform(post("/api/backlog")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"gameId": %d, "status": "WANT_TO_PLAY", "priority": "HIGH", "notes": "Clássico"}
                                """.formatted(gameId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status", is("WANT_TO_PLAY")))
                .andReturn();
        long backlogId = objectMapper.readTree(backlogRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(patch("/api/backlog/{id}", backlogId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"status": "COMPLETED", "priority": "HIGH", "notes": "Zerado com todos os finais"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("COMPLETED")));

        // 3. Publicar e editar análise
        MvcResult reviewRes = mockMvc.perform(post("/api/reviews")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"gameId": %d, "rating": 5, "headline": "Obra-prima", "content": "Excelente", "playedPlatform": "PC", "recommended": true}
                                """.formatted(gameId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.rating", is(5)))
                .andReturn();
        long reviewId = objectMapper.readTree(reviewRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/reviews/{id}", reviewId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"rating": 5, "headline": "Obra-prima atemporal", "content": "Trilha sonora perfeita", "playedPlatform": "PC", "recommended": true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.headline", is("Obra-prima atemporal")));

        // 4. Criar lista personalizada e adicionar o jogo
        MvcResult listRes = mockMvc.perform(post("/api/lists")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Melhores RPGs", "description": "Favoritos de todos os tempos"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        long listId = objectMapper.readTree(listRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/lists/{listId}/games/{gameId}", listId, gameId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.games[0].title", is("Chrono Trigger")));

        // 5. Registrar sessão no diário e verificar eventos automáticos
        mockMvc.perform(post("/api/diary/sessions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"gameId": %d, "hoursPlayed": 3.5, "description": "Cheguei em 12.000 BC"}
                                """.formatted(gameId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.eventType", is("PLAY_SESSION")));

        mockMvc.perform(get("/api/diary").param("gameId", String.valueOf(gameId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(5)))
                .andExpect(jsonPath("$[*].eventType", hasItem("ADDED_TO_BACKLOG")))
                .andExpect(jsonPath("$[*].eventType", hasItem("STATUS_CHANGED")))
                .andExpect(jsonPath("$[*].eventType", hasItem("REVIEWED")))
                .andExpect(jsonPath("$[*].eventType", hasItem("ADDED_TO_LIST")))
                .andExpect(jsonPath("$[*].eventType", hasItem("PLAY_SESSION")));

        // 6. Limpeza / exclusões
        mockMvc.perform(delete("/api/lists/{listId}/games/{gameId}", listId, gameId)).andExpect(status().isOk());
        mockMvc.perform(delete("/api/lists/{listId}", listId)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/reviews/{reviewId}", reviewId)).andExpect(status().isNoContent());
        mockMvc.perform(delete("/api/backlog/{backlogId}", backlogId)).andExpect(status().isNoContent());
    }

    @Test
    void indexHtmlIsServed() throws Exception {
        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk());
    }
}
