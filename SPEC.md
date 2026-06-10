# MongoDB Upsert API - Specification

## 1. Project Overview
- **Project name**: test-mongodb-upsert
- **Type**: Spring Boot REST API
- **Core functionality**: Single API endpoint to upsert documents in any MongoDB collection
- **Target users**: Developers needing a simple MongoDB upsert microservice

## 2. Functionality Specification

### Core Features
- **Single endpoint**: `POST /api/collections/{collectionName}/upsert`
- **Path parameter**: `collectionName` - the target MongoDB collection
- **Request body**: JSON array of documents to upsert
- **Upsert behavior**: Insert if document with matching `_id` doesn't exist, update if it does
- **Bulk operation**: All documents in array are upserted; partial failures return error for the batch

### Request/Response
- **Request body**: JSON array of documents, each must contain `_id` field
  ```json
  [{"_id": "1", "name": "test1"}, {"_id": "2", "name": "test2"}]
  ```
- **Response**: 
  - Success (200): `{totalMatched, totalModified, results: [{matchedCount, modifiedCount, upsertedId}]}`
  - Error (4xx/5xx): `{error: "message"}`

### Configuration
- All MongoDB connection options in `src/main/resources/config.yaml`
- Config file excluded from git (via `.gitignore`)

### Edge Cases
- Empty or null array → 400 Bad Request
- Any document missing `_id` field → 400 Bad Request (at document index)
- Invalid JSON → 400 Bad Request
- MongoDB connection failure → 500 Internal Server Error
- Empty collection name → 400 Bad Request

## 3. Technical Stack
- Spring Boot 3.x
- Spring Data MongoDB
- Java 17+
- Maven build

## 4. File Structure
```
src/main/java/com/example/upsert/
  ├── UpsertApplication.java
  └── controller/
      └── CollectionController.java
src/main/resources/
  ├── application.yml
  └── config.yaml (git-ignored)
src/test/java/com/example/upsert/
  └── controller/
      └── CollectionControllerTest.java
.gitignore
pom.xml
```