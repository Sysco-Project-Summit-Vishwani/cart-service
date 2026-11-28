package com.example.cart_service;

import com.example.cart_service.repository.CartRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CartControllerTest {

    private static final String BASE = "/api/v1/carts";

    @Autowired
    MockMvc mvc;
    @Autowired
    CartRepository cartRepository;

    @BeforeEach
    void clean() { cartRepository.deleteAll(); }

    @Test
    void addThenListThenClearOverHttp() throws Exception {
        mvc.perform(post(BASE + "/items").header("X-User-Id", "u1")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"productId\":5,\"quantity\":2}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.quantity").value(2));
        mvc.perform(get(BASE).header("X-User-Id", "u1"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].productId").value(5));
        mvc.perform(get(BASE).header("X-User-Id", "u2"))
                .andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        mvc.perform(delete(BASE).header("X-User-Id", "u1")).andExpect(status().isNoContent());
        mvc.perform(get(BASE).header("X-User-Id", "u1")).andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void missingUserHeaderAndBadQuantityAre400() throws Exception {
        mvc.perform(get(BASE)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.status").value(400));
        mvc.perform(post(BASE + "/items").header("X-User-Id", "u1")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"productId\":5,\"quantity\":0}"))
                .andExpect(status().isBadRequest());
    }
}