package com.example.quoteapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class QuoteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthReturnsUp() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void randomQuoteReturnsAQuote() throws Exception {
        mockMvc.perform(get("/quotes/random"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").exists());
    }

    @Test
    void createQuote() throws Exception {
        mockMvc.perform(post("/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Automate everything\",\"author\":\"Someone\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.author").value("Someone"));
    }

    @Test
    void createQuoteRequiresText() throws Exception {
        mockMvc.perform(post("/quotes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"author\":\"Someone\"}"))
                .andExpect(status().isBadRequest());
    }
}
