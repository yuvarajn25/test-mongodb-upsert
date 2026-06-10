package com.example.upsert.service;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CollectionService {

    private final MongoTemplate mongoTemplate;

    public CollectionService(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    public UpsertResult upsert(String collectionName, Map<String, Object> document) {
        Object idValue = document.get("_id");
        Query query = new Query(Criteria.where("_id").is(idValue));

        Update update = buildUpdate(document);

        var result = mongoTemplate.upsert(query, update, collectionName);
        
        return new UpsertResult(
            result.getMatchedCount(),
            result.getModifiedCount(),
            result.getUpsertedId() != null ? result.getUpsertedId().toString() : null
        );
    }

    public List<UpsertResult> bulkUpsert(String collectionName, List<Map<String, Object>> documents) {
        List<UpsertResult> results = new ArrayList<>();
        for (Map<String, Object> document : documents) {
            results.add(upsert(collectionName, document));
        }
        return results;
    }

    private Update buildUpdate(Map<String, Object> document) {
        Update update = new Update();
        for (Map.Entry<String, Object> entry : document.entrySet()) {
            if (!"_id".equals(entry.getKey())) {
                update.set(entry.getKey(), entry.getValue());
            }
        }
        return update;
    }
}