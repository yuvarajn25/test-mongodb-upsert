package com.example.upsert.controller;

import com.example.upsert.service.CollectionService;
import com.example.upsert.service.UpsertResult;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/collections")
public class CollectionController {

    private final CollectionService collectionService;

    public CollectionController(CollectionService collectionService) {
        this.collectionService = collectionService;
    }

    @PostMapping("/{collectionName}/upsert")
    public ResponseEntity<?> upsert(
            @PathVariable String collectionName,
            @RequestBody List<Map<String, Object>> documents) {

        if (collectionName == null || collectionName.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Collection name is required"));
        }

        if (documents == null || documents.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Document body is required"));
        }

        for (int i = 0; i < documents.size(); i++) {
            Map<String, Object> doc = documents.get(i);
            if (doc == null || !doc.containsKey("_id")) {
                return ResponseEntity.badRequest().body(Map.of(
                    "error", "Document at index " + i + " must contain _id field"
                ));
            }
        }

        try {
            var results = collectionService.bulkUpsert(collectionName, documents);
            return ResponseEntity.ok(Map.of(
                "totalMatched", results.stream().mapToLong(UpsertResult::matchedCount).sum(),
                "totalModified", results.stream().mapToLong(UpsertResult::modifiedCount).sum(),
                "results", results
            ));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", e.getMessage()));
        }
    }
}