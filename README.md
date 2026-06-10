# MongoDB Upsert API

A Spring Boot REST API for bulk upsert operations on MongoDB collections.

## Quick Start

### 1. Configure MongoDB

Copy and edit the config file:
```bash
cp config.yaml.example config.yaml
```

Update `config.yaml` with your MongoDB connection details:
```yaml
mongo:
  host: "localhost"
  port: 27017
  database: "test"
  username: ""
  password: ""
```

Or set via environment variable:
```bash
export MONGO_URI=mongodb://localhost:27017/test
```

### 2. Build & Run

```bash
mvn spring-boot:run
```

The API will start on `http://localhost:8080`.

## API Usage

### Bulk Upsert

**Endpoint:** `POST /api/collections/{collectionName}/upsert`

**Request Body:** JSON array of documents (each must have `_id`)

```bash
curl -X POST http://localhost:8080/api/collections/mycollection/upsert \
  -H "Content-Type: application/json" \
  -d '[
    {"_id": "1", "name": "Alice", "email": "alice@example.com"},
    {"_id": "2", "name": "Bob", "email": "bob@example.com"}
  ]'
```

**Response:**
```json
{
  "totalMatched": 1,
  "totalModified": 1,
  "results": [
    {"matchedCount": 0, "modifiedCount": 0, "upsertedId": "1"},
    {"matchedCount": 1, "modifiedCount": 1, "upsertedId": null}
  ]
}
```

### Behavior

- **Document exists** (`_id` matches): Updates the existing document
- **Document doesn't exist**: Inserts new document with the given `_id`
- All operations in a request are processed; if one fails, the entire batch returns an error

### Error Responses

| Status | Condition |
|--------|-----------|
| 400 | Empty array, or any document missing `_id` |
| 500 | MongoDB connection error |

```json
{"error": "Document at index 0 must contain _id field"}
```

## Configuration

| Setting | Environment Variable | Default |
|---------|---------------------|---------|
| MongoDB URI | `MONGO_URI` | `mongodb://localhost:27017/test` |
| Server Port | `SERVER_PORT` | `8080` |

## Project Structure

```
src/main/java/com/example/upsert/
  ├── UpsertApplication.java        # Spring Boot entry point
  ├── controller/
  │   └── CollectionController.java # REST endpoint
  └── service/
      ├── CollectionService.java    # Business logic
      └── UpsertResult.java         # Result record
```

## Testing

```bash
mvn test
```
