package cl.michel.mmconecta.backend.workshop;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
class WorkshopControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsReadsUpdatesAndDeletesWorkshop() throws Exception {
        String body = "{\"title\":\"Masa madre\",\"category\":\"Panadería\",\"description\":\"Taller práctico\"}";

        String created = mockMvc.perform(post("/api/workshops")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Masa madre"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        long id = Long.parseLong(created.replaceAll(".*\\\"id\\\":(\\d+).*", "$1"));

        mockMvc.perform(get("/api/workshops/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("Panadería"));

        mockMvc.perform(put("/api/workshops/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Masa madre actualizada\",\"category\":\"Panadería\",\"description\":\"Taller actualizado\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Masa madre actualizada"));

        mockMvc.perform(delete("/api/workshops/{id}", id))
                .andExpect(status().isNoContent());
    }
}
