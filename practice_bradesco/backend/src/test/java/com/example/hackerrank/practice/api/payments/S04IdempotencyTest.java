package com.example.hackerrank.practice.api.payments;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

/** S04 — Idempotência no POST /payments. */
@SpringBootTest
@AutoConfigureMockMvc
class S04IdempotencyTest {

    static final String BODY = "{\"amount\":150.75,\"currency\":\"BRL\",\"description\":\"pedido 42\"}";
    static final String OTHER_BODY = "{\"amount\":999.00,\"currency\":\"BRL\",\"description\":\"pedido 42\"}";

    @Autowired
    MockMvc mvc;

    @Autowired
    PaymentService service;

    ResultActions pay(String key, String body) throws Exception {
        var req = post("/payments").contentType(MediaType.APPLICATION_JSON).content(body);
        if (key != null) {
            req = req.header("Idempotency-Key", key);
        }
        return mvc.perform(req);
    }

    static String newKey() {
        return UUID.randomUUID().toString();
    }

    @Nested
    @Tag("visible")
    class Visible {

        @Test
        void S04_firstRequestReturns201WithCreatedPayment() throws Exception {
            pay(newKey(), BODY)
                    .andExpect(status().isCreated())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                    .andExpect(jsonPath("$.id").isNumber())
                    .andExpect(jsonPath("$.amount").value(150.75))
                    .andExpect(jsonPath("$.currency").value("BRL"))
                    .andExpect(jsonPath("$.description").value("pedido 42"));
        }

        @Test
        void S04_missingHeaderReturns400() throws Exception {
            pay(null, BODY).andExpect(status().isBadRequest());
        }
    }

    @Nested
    @Tag("hidden")
    class Hidden {

        @Test
        void S04_sameKeySameBodyReturns200WithSameResponse() throws Exception {
            String key = newKey();
            String first = pay(key, BODY).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
            String second = pay(key, BODY).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
            String third = pay(key, BODY).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

            assertThat((Object) JsonPath.read(second, "$.id")).isEqualTo(JsonPath.read(first, "$.id"));
            assertThat(second).isEqualTo(first);
            assertThat(third).isEqualTo(first);
        }

        @Test
        void S04_repeatedRequestsDoNotDuplicateRecord() throws Exception {
            String key = newKey();
            long before = service.count();

            pay(key, BODY).andExpect(status().isCreated());
            pay(key, BODY).andExpect(status().isOk());
            pay(key, BODY).andExpect(status().isOk());

            assertThat(service.count() - before).isEqualTo(1);
        }

        @Test
        void S04_sameKeyDifferentBodyReturns422() throws Exception {
            String key = newKey();
            pay(key, BODY).andExpect(status().isCreated());

            pay(key, OTHER_BODY).andExpect(status().isUnprocessableContent());
        }

        @Test
        void S04_differentKeysCreateDifferentPayments() throws Exception {
            String a = pay(newKey(), BODY).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
            String b = pay(newKey(), BODY).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();

            assertThat((Object) JsonPath.read(a, "$.id")).isNotEqualTo(JsonPath.read(b, "$.id"));
        }

        @Test
        void S04_blankHeaderReturns400() throws Exception {
            pay("   ", BODY).andExpect(status().isBadRequest());
        }
    }
}
