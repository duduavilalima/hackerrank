package com.example.hackerrank.practice.api.trades;

import static com.example.hackerrank.practice.api.trades.TradeJson.trade;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

/**
 * S01 — Trades API. O contexto Spring é compartilhado: cada teste usa um {@code user_id} próprio
 * e só confia nos ids devolvidos pela própria API.
 */
@SpringBootTest
@AutoConfigureMockMvc
class S01TradesApiTest {

    private static final AtomicLong USER_IDS = new AtomicLong(10_000);

    @Autowired
    MockMvc mvc;

    static long newUser() {
        return USER_IDS.incrementAndGet();
    }

    long create(String body) throws Exception {
        String response = mvc.perform(post("/trades").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(response, "$.id")).longValue();
    }

    static void assertHasFieldError(String responseBody, String snakeName, String camelName) {
        Map<String, Object> errors = JsonPath.read(responseBody, "$.errors");
        assertThat(errors.keySet()).as("errors deve conter o campo %s", snakeName).containsAnyOf(snakeName, camelName);
        Object msg = errors.containsKey(snakeName) ? errors.get(snakeName) : errors.get(camelName);
        assertThat(msg).as("mensagem do campo %s", snakeName).isInstanceOf(String.class);
        assertThat((String) msg).isNotBlank();
    }

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void S01_shouldCreateTradeAndReturn201WithBody() throws Exception {
            long user = newUser();
            mvc.perform(post("/trades").contentType(MediaType.APPLICATION_JSON)
                            .content(trade("buy", user, "ABX", 30, 134)))
                    .andExpect(status().isCreated())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.type").value("buy"))
                    .andExpect(jsonPath("$.user_id").value(user))
                    .andExpect(jsonPath("$.symbol").value("ABX"))
                    .andExpect(jsonPath("$.shares").value(30))
                    .andExpect(jsonPath("$.price").value(134))
                    .andExpect(jsonPath("$.timestamp").value(1531522701000L));
        }

        @Test
        void S01_shouldGetTradeById() throws Exception {
            long user = newUser();
            long id = create(trade("sell", user, "XYZ", 10, 99.5));

            mvc.perform(get("/trades/{id}", id))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.id").value(id))
                    .andExpect(jsonPath("$.type").value("sell"))
                    .andExpect(jsonPath("$.user_id").value(user))
                    .andExpect(jsonPath("$.symbol").value("XYZ"));
        }

        @Test
        void S01_shouldListTradesOrderedByIdAsc() throws Exception {
            long user = newUser();
            long a = create(trade("buy", user, "AAA", 1, 1));
            long b = create(trade("sell", user, "BBB", 2, 2));
            long c = create(trade("buy", user, "CCC", 3, 3));

            String body = mvc.perform(get("/trades"))
                    .andExpect(status().isOk())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andReturn().getResponse().getContentAsString();

            List<Number> ids = JsonPath.read(body, "$[*].id");
            List<Long> asLongs = ids.stream().map(Number::longValue).toList();
            assertThat(asLongs).contains(a, b, c).isSorted();
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void S01_shouldUseSnakeCaseInJson() throws Exception {
            long id = create(trade("buy", newUser(), "ABX", 30, 134));

            String body = mvc.perform(get("/trades/{id}", id)).andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();

            assertThat(body).contains("\"user_id\"").doesNotContain("\"userId\"");
        }

        @Test
        void S01_shouldIgnoreIdSentInPost() throws Exception {
            long user = newUser();
            String withId = "{\"id\":999999," + trade("buy", user, "ABX", 5, 10).substring(1);

            long first = create(withId);
            long second = create(withId);

            assertThat(first).isNotEqualTo(999999L);
            assertThat(second).isNotEqualTo(first);
        }

        @Test
        void S01_shouldReturn404WithMessageWhenTradeNotFound() throws Exception {
            mvc.perform(get("/trades/{id}", 987_654_321L))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.message").value("Trade not found"));
        }

        static Stream<Arguments> invalidTrades() {
            long u = 1L;
            return Stream.of(
                    Arguments.of("type inválido", trade("hold", u, "ABX", 10, 10), "type", "type"),
                    Arguments.of("type ausente", trade(null, u, "ABX", 10, 10), "type", "type"),
                    Arguments.of("shares = 0", trade("buy", u, "ABX", 0, 10), "shares", "shares"),
                    Arguments.of("shares = 101", trade("buy", u, "ABX", 101, 10), "shares", "shares"),
                    Arguments.of("shares negativo", trade("buy", u, "ABX", -5, 10), "shares", "shares"),
                    Arguments.of("price = 0", trade("buy", u, "ABX", 10, 0), "price", "price"),
                    Arguments.of("price negativo", trade("buy", u, "ABX", 10, -1), "price", "price"),
                    Arguments.of("symbol vazio", trade("buy", u, "", 10, 10), "symbol", "symbol"),
                    Arguments.of("symbol em branco", trade("buy", u, "   ", 10, 10), "symbol", "symbol"),
                    Arguments.of("user_id ausente", trade("buy", null, "ABX", 10, 10), "user_id", "userId"));
        }

        @ParameterizedTest(name = "{0}")
        @MethodSource("invalidTrades")
        void S01_shouldReturn400WithErrorsMapWhenValidationFails(String label, String body, String snake, String camel)
                throws Exception {
            String response = mvc.perform(post("/trades").contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors").isMap())
                    .andReturn().getResponse().getContentAsString();

            assertHasFieldError(response, snake, camel);
        }

        @ParameterizedTest
        @ValueSource(ints = {1, 100})
        void S01_shouldAcceptSharesBoundaries(int shares) throws Exception {
            mvc.perform(post("/trades").contentType(MediaType.APPLICATION_JSON)
                            .content(trade("sell", newUser(), "ABX", shares, 0.01)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.shares").value(shares));
        }

        @Test
        void S01_shouldFilterByUserId() throws Exception {
            long user = newUser();
            long a = create(trade("buy", user, "AAA", 1, 1));
            long b = create(trade("sell", user, "BBB", 1, 1));
            create(trade("buy", newUser(), "CCC", 1, 1));

            mvc.perform(get("/trades").param("user_id", String.valueOf(user)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].id").value(a))
                    .andExpect(jsonPath("$[1].id").value(b));
        }

        @Test
        void S01_shouldFilterByType() throws Exception {
            long user = newUser();
            long sell = create(trade("sell", user, "AAA", 1, 1));
            create(trade("buy", user, "BBB", 1, 1));

            String body = mvc.perform(get("/trades").param("type", "sell"))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();

            List<String> types = JsonPath.read(body, "$[*].type");
            List<Number> ids = JsonPath.read(body, "$[*].id");
            assertThat(types).isNotEmpty().containsOnly("sell");
            assertThat(ids.stream().map(Number::longValue).toList()).contains(sell).isSorted();
        }

        @Test
        void S01_shouldCombineTypeAndUserIdFilters() throws Exception {
            long user = newUser();
            create(trade("buy", user, "AAA", 1, 1));
            long sell1 = create(trade("sell", user, "BBB", 1, 1));
            long sell2 = create(trade("sell", user, "CCC", 1, 1));
            create(trade("sell", newUser(), "DDD", 1, 1));

            mvc.perform(get("/trades").param("type", "sell").param("user_id", String.valueOf(user)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].id").value(sell1))
                    .andExpect(jsonPath("$[1].id").value(sell2));
        }

        @Test
        void S01_filterWithNoMatchesReturnsEmptyList() throws Exception {
            mvc.perform(get("/trades").param("user_id", "123456789"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.length()").value(0));
        }

        @ParameterizedTest
        @ValueSource(strings = {"PUT", "PATCH", "DELETE"})
        void S01_shouldReturn405ForUpdateAndDelete(String method) throws Exception {
            long id = create(trade("buy", newUser(), "ABX", 1, 1));
            MockHttpServletRequestBuilder request = switch (HttpMethod.valueOf(method).name()) {
                case "PUT" -> put("/trades/{id}", id);
                case "PATCH" -> patch("/trades/{id}", id);
                default -> delete("/trades/{id}", id);
            };

            mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(trade("sell", 1L, "X", 1, 1)))
                    .andExpect(status().isMethodNotAllowed());

            // o trade continua intacto
            mvc.perform(get("/trades/{id}", id)).andExpect(status().isOk()).andExpect(jsonPath("$.type").value("buy"));
        }
    }
}
