package com.example.upsert.controller;

import com.example.upsert.service.CollectionService;
import com.example.upsert.service.UpsertResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CollectionController.class)
class CollectionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CollectionService collectionService;

    @Test
    void upsert_withValidDocuments_returnsOk() throws Exception {
        List<Map<String, Object>> documents = new ArrayList<>();
        Map<String, Object> doc1 = new HashMap<>();
        doc1.put("_id", "1");
        doc1.put("name", "test1");
        documents.add(doc1);

        Map<String, Object> doc2 = new HashMap<>();
        doc2.put("_id", "2");
        doc2.put("name", "test2");
        documents.add(doc2);

        when(collectionService.bulkUpsert(eq("testCollection"), any()))
            .thenReturn(List.of(
                new UpsertResult(0L, 0L, "1"),
                new UpsertResult(1L, 1L, null)
            ));

        mockMvc.perform(post("/api/collections/testCollection/upsert")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(documents)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalMatched").value(1))
            .andExpect(jsonPath("$.totalModified").value(1))
            .andExpect(jsonPath("$.results").isArray())
            .andExpect(jsonPath("$.results[0].upsertedId").value("1"))
            .andExpect(jsonPath("$.results[1].upsertedId").doesNotExist());
    }

    @Test
    void upsert_withEmptyArray_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/collections/testCollection/upsert")
                .contentType(MediaType.APPLICATION_JSON)
                .content("[]"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Document body is required"));
    }

    @Test
    void upsert_withDocumentMissingId_returnsBadRequest() throws Exception {
        List<Map<String, Object>> documents = new ArrayList<>();
        Map<String, Object> doc = new HashMap<>();
        doc.put("name", "test");
        documents.add(doc);

        mockMvc.perform(post("/api/collections/testCollection/upsert")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(documents)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Document at index 0 must contain _id field"));
    }

    @Test
    void upsert_withSecondDocumentMissingId_returnsBadRequest() throws Exception {
        List<Map<String, Object>> documents = new ArrayList<>();
        Map<String, Object> doc1 = new HashMap<>();
        doc1.put("_id", "1");
        documents.add(doc1);

        Map<String, Object> doc2 = new HashMap<>();
        doc2.put("name", "test");
        documents.add(doc2);

        mockMvc.perform(post("/api/collections/testCollection/upsert")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(documents)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.error").value("Document at index 1 must contain _id field"));
    }

    @Test
    void upsert_whenServiceThrows_returns500() throws Exception {
        List<Map<String, Object>> documents = new ArrayList<>();
        Map<String, Object> doc = new HashMap<>();
        doc.put("_id", "1");
        documents.add(doc);

        when(collectionService.bulkUpsert(any(), any()))
            .thenThrow(new RuntimeException("MongoDB error"));

        mockMvc.perform(post("/api/collections/testCollection/upsert")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(documents)))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.error").value("MongoDB error"));
    }
}
