package org.example.urlcompactor.urlcompactor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class LinkApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper mapper;

    @Test
    void shouldCreateAndFetchByIdAndSlug() throws Exception {
        String payload = """
            {
              "targetUrl": "https://example.com/a/b?x=1",
              "customSlug": "cvdemo1"
            }
            """;
        String create = mvc.perform(post("/api/links")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/cvdemo1"))
                .andReturn().getResponse().getContentAsString();

        JsonNode json = mapper.readTree(create);
        UUID id = UUID.fromString(json.get("id").asText());
        assertThat(json.get("slug").asText()).isEqualTo("cvdemo1");
        assertThat(json.get("targetUrl").asText()).isEqualTo("https://example.com/a/b?x=1");

        // Поиск созданного URL по id
        String byId = mvc.perform(get("/api/links/{id}", id))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode j1 = mapper.readTree(byId);
        assertThat(j1.get("slug").asText()).isEqualTo("cvdemo1");

        // Поиск созданного URL по slug
        String bySlug = mvc.perform(get("/api/links/slug/{slug}", "cvdemo1"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        JsonNode j2 = mapper.readTree(bySlug);
        assertThat(j2.get("targetUrl").asText()).isEqualTo("https://example.com/a/b?x=1");
    }

    @Test
    void shouldReturnConflictOnDuplicateCustomSlug() throws Exception {
        String payload = """
            { "targetUrl": "https://example.com/dup", "customSlug": "duptag" }
            """;
        mvc.perform(post("/api/links").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isCreated());

        mvc.perform(post("/api/links").contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isConflict());
    }

    @Test
    void shouldCreateWithRandomSlugWhenCustomMissing() throws Exception {
        String payload = """
            { "targetUrl": "https://example.com/random" }
            """;
        String create = mvc.perform(post("/api/links")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        JsonNode json = mapper.readTree(create);
        String slug = json.get("slug").asText();
        assertThat(slug).isNotBlank();
        assertThat(slug.length()).isBetween(4, 32);
    }

    @Test
    void shouldRedirectKnownSlug() throws Exception {
        // Создаём ссылку с указанным вручную slug
        String payload = """
            { "targetUrl": "https://github.com/", "customSlug": "ghcv" }
            """;
        mvc.perform(post("/api/links")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated());

        // Переход по slug должен быть успешным и на сохранённый URL
        mvc.perform(get("/ghcv"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "https://github.com/"));
    }

    @Test
    void shouldReturn404ForUnknownSlugInApiAndRedirect() throws Exception {
        mvc.perform(get("/api/links/slug/{slug}", "nope123"))
                .andExpect(status().isNotFound());

        mvc.perform(get("/nope123"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldValidateBadCustomSlug() throws Exception {
        String payload = """
            { "targetUrl": "https://example.com/", "customSlug": "bad slug!" }
            """;
        mvc.perform(post("/api/links")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteShouldRemoveLink() throws Exception {
        String create = mvc.perform(post("/api/links")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            { "targetUrl": "https://remove.me/", "customSlug": "todelete" }
                            """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        UUID id = UUID.fromString(mapper.readTree(create).get("id").asText());

        mvc.perform(delete("/api/links/{id}", id))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/links/{id}", id))
                .andExpect(status().isNotFound());
    }
}
