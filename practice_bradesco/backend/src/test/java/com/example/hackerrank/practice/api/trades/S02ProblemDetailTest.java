package com.example.hackerrank.practice.api.trades;

import static com.example.hackerrank.practice.api.trades.TradeJson.trade;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** S02 — Erros no padrão RFC 9457 (ProblemDetail). */
@SpringBootTest
@AutoConfigureMockMvc
@Import(S02ProblemDetailTest.BoomController.class)
class S02ProblemDetailTest {

    /** Endpoint só de teste, para provocar uma exceção inesperada (500). */
    @RestController
    static class BoomController {
        @GetMapping("/trades-test/boom")
        String boom() {
            throw new IllegalStateException("segredo interno: senha=123");
        }
    }

    @Autowired
    MockMvc mvc;

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void S02_validationErrorIsProblemDetailWithErrorsExtension() throws Exception {
            mvc.perform(post("/trades").contentType(MediaType.APPLICATION_JSON).content(trade("buy", 1L, "ABX", 0, 10)))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.type").isString())
                    .andExpect(jsonPath("$.title").isString())
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.detail").isString())
                    .andExpect(jsonPath("$.errors").isMap())
                    .andExpect(jsonPath("$.errors.shares").isString());
        }

        @Test
        void S02_notFoundIsProblemDetail() throws Exception {
            mvc.perform(get("/trades/{id}", 555_555_555L))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(404))
                    .andExpect(jsonPath("$.title").isString())
                    .andExpect(jsonPath("$.detail").isString());
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void S02_malformedJsonReturns400WithMalformedRequestTitle() throws Exception {
            mvc.perform(post("/trades").contentType(MediaType.APPLICATION_JSON).content("{\"type\": \"buy\", "))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(400))
                    .andExpect(jsonPath("$.title").value("Malformed request"));
        }

        @Test
        void S02_wrongJsonTypeIsAlsoMalformedRequest() throws Exception {
            mvc.perform(post("/trades").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"type\":\"buy\",\"user_id\":1,\"symbol\":\"A\",\"shares\":\"muitas\",\"price\":1}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("Malformed request"));
        }

        @Test
        void S02_unexpectedExceptionReturns500WithoutStackTrace() throws Exception {
            String body = mvc.perform(get("/trades-test/boom"))
                    .andExpect(status().isInternalServerError())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(500))
                    .andReturn().getResponse().getContentAsString();

            assertThat(body)
                    .doesNotContain("IllegalStateException")
                    .doesNotContain("segredo interno")
                    .doesNotContain("\tat ")
                    .doesNotContain("\"trace\"");
        }
    }
}
