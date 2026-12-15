package com.example.hackerrank.practice.api.trades;

import static com.example.hackerrank.practice.api.trades.TradeJson.trade;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

/**
 * S03 — Paginação e ordenação. A property exclusiva dá a esta classe um contexto Spring só dela
 * (repositório começa vazio), semeado uma única vez com 15 trades: o trade i (1..15) tem
 * price = 10·i e timestamp decrescente em i.
 *
 * <p>Não use {@code @DirtiesContext} aqui: com {@code @JsonNaming}, o Jackson 3 reaproveita o
 * {@code HandlerInstantiator} de um contexto já fechado e o POST passa a falhar com 500.
 */
@SpringBootTest(properties = "practice.s03.isolated-context=true")
@AutoConfigureMockMvc
class S03PaginationTest {

    private static final AtomicBoolean SEEDED = new AtomicBoolean();

    static final long BASE_TS = 1_700_000_000_000L;

    @Autowired
    MockMvc mvc;

    @BeforeEach
    void seed() throws Exception {
        if (SEEDED.get()) {
            return;
        }
        for (int i = 1; i <= 15; i++) {
            mvc.perform(post("/trades").contentType(MediaType.APPLICATION_JSON)
                            .content(trade(i % 2 == 0 ? "buy" : "sell", 77L, "S" + i, i, i * 10, BASE_TS - i * 1_000L)))
                    .andExpect(status().isCreated());
        }
        SEEDED.set(true);
    }

    String page(String page, String size, String sort) throws Exception {
        var req = get("/trades/page");
        if (page != null) req = req.param("page", page);
        if (size != null) req = req.param("size", size);
        if (sort != null) req = req.param("sort", sort);
        return mvc.perform(req).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    static List<Double> prices(String body) {
        List<Number> raw = JsonPath.read(body, "$.content[*].price");
        return raw.stream().map(Number::doubleValue).toList();
    }

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void S03_shouldReturnFirstPageSortedByPriceDesc() throws Exception {
            String body = page("0", "10", "price,desc");

            assertThat((Integer) JsonPath.read(body, "$.page")).isZero();
            assertThat((Integer) JsonPath.read(body, "$.size")).isEqualTo(10);
            assertThat(((Number) JsonPath.read(body, "$.totalElements")).longValue()).isEqualTo(15L);
            assertThat((Integer) JsonPath.read(body, "$.totalPages")).isEqualTo(2);
            assertThat(prices(body)).hasSize(10).first().isEqualTo(150.0);
            assertThat(prices(body)).isSortedAccordingTo((a, b) -> Double.compare(b, a));
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void S03_secondPageHasRemainingItems() throws Exception {
            String body = page("1", "10", "price,desc");

            assertThat(prices(body)).containsExactly(50.0, 40.0, 30.0, 20.0, 10.0);
            assertThat((Integer) JsonPath.read(body, "$.page")).isEqualTo(1);
        }

        @Test
        void S03_pageBeyondRangeIsEmptyButKeepsTotals() throws Exception {
            String body = page("5", "10", "price,desc");

            assertThat(prices(body)).isEmpty();
            assertThat(((Number) JsonPath.read(body, "$.totalElements")).longValue()).isEqualTo(15L);
            assertThat((Integer) JsonPath.read(body, "$.totalPages")).isEqualTo(2);
        }

        @Test
        void S03_shouldSortByTimestampAsc() throws Exception {
            String body = page("0", "3", "timestamp,asc");

            List<Number> ts = JsonPath.read(body, "$.content[*].timestamp");
            assertThat(ts.stream().map(Number::longValue).toList())
                    .containsExactly(BASE_TS - 15_000L, BASE_TS - 14_000L, BASE_TS - 13_000L);
        }

        @Test
        void S03_shouldSortByIdDesc() throws Exception {
            String body = page("0", "15", "id,desc");

            List<Number> ids = JsonPath.read(body, "$.content[*].id");
            assertThat(ids.stream().map(Number::longValue).toList())
                    .hasSize(15).isSortedAccordingTo((a, b) -> Long.compare(b, a));
        }

        @Test
        void S03_contentUsesSnakeCaseButPageUsesCamelCase() throws Exception {
            String body = page("0", "1", "id,asc");

            assertThat(body).contains("\"totalElements\"", "\"totalPages\"", "\"user_id\"");
        }

        @Test
        void S03_sizeOf50IsAccepted() throws Exception {
            String body = page("0", "50", "price,asc");

            assertThat(prices(body)).hasSize(15).first().isEqualTo(10.0);
            assertThat((Integer) JsonPath.read(body, "$.totalPages")).isEqualTo(1);
        }

        @ParameterizedTest
        @ValueSource(strings = {"51", "1000"})
        void S03_sizeAbove50Returns400(String size) throws Exception {
            mvc.perform(get("/trades/page").param("page", "0").param("size", size).param("sort", "price,desc"))
                    .andExpect(status().isBadRequest());
        }

        @ParameterizedTest
        @ValueSource(strings = {"symbol,asc", "shares,desc", "user_id,asc"})
        void S03_sortByUnsupportedFieldReturns400(String sort) throws Exception {
            mvc.perform(get("/trades/page").param("page", "0").param("size", "10").param("sort", sort))
                    .andExpect(status().isBadRequest());
        }

        @Test
        void S03_contentItemsHaveTradeShape() throws Exception {
            mvc.perform(get("/trades/page").param("page", "0").param("size", "1").param("sort", "price,desc"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].symbol").value("S15"))
                    .andExpect(jsonPath("$.content[0].user_id").value(77));
        }
    }
}
