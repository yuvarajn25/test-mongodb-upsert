package com.example.upsert.service;

public record UpsertResult(long matchedCount, long modifiedCount, String upsertedId) {}