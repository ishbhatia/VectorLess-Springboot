# Vectorless RAG Tutorial with PageIndex

**No Vector Database. No Chunking. No Embeddings. Just Reasoning.**

This Spring Boot application demonstrates how to build a RAG (Retrieval-Augmented Generation) system using [PageIndex](https://pageindex.ai) — a reasoning-based approach that eliminates the need for vector databases, embedding models, and document chunking.

## How Vectorless RAG Works

```
Traditional RAG:   Document → Chunk → Embed → Store in VectorDB → Similarity Search → Answer
Vectorless RAG:    Document → Tree Index → LLM Reasoning → Page Retrieval → Answer
```

PageIndex preserves the **natural structure** of your documents (pages, sections, headings) and uses LLM-guided reasoning to navigate this structure and find relevant information.

## Quick Start

### 1. Get a PageIndex API Key

Sign up at [https://dash.pageindex.ai/](https://dash.pageindex.ai/) to get your free API key.

### 2. Configure

Edit `src/main/resources/application.properties`:

```properties
pageindex.api.key=YOUR_PAGEINDEX_API_KEY_HERE
```

### 3. Run

```bash
./mvnw spring-boot:run
```

### 4. Use

**Upload a PDF:**
```bash
curl -X POST http://localhost:8080/api/documents/upload \
  -F "file=@your-document.pdf"
```

**Check processing status:**
```bash
curl http://localhost:8080/api/documents/{doc_id}/status
```

**Ask a question (Vectorless RAG):**
```bash
curl -X POST http://localhost:8080/api/chat \
  -H "Content-Type: application/json" \
  -d '{
    "question": "What are the key findings in this document?",
    "doc_id": "pi-abc123def456"
  }'
```

**Full workflow demo (upload + wait + ask in one call):**
```bash
curl -X POST http://localhost:8080/api/demo/full-workflow \
  -F "file=@your-document.pdf" \
  -F "question=Summarize the main points"
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/info` | Application info and available endpoints |
| POST | `/api/documents/upload` | Upload a PDF document |
| GET | `/api/documents/{docId}/status` | Check processing status |
| GET | `/api/documents/{docId}/tree` | View the tree index structure |
| GET | `/api/documents` | List all documents |
| DELETE | `/api/documents/{docId}` | Delete a document |
| POST | `/api/chat` | Ask questions (vectorless RAG) |
| POST | `/api/chat/stream` | Streaming chat response (SSE) |
| POST | `/api/demo/full-workflow` | End-to-end demo |

## Why Vectorless RAG?

| Aspect | Traditional RAG | Vectorless RAG (PageIndex) |
|--------|----------------|---------------------------|
| Document Processing | Chunk → Embed → Store | Build tree index |
| Storage | Vector database required | No external DB needed |
| Retrieval | Cosine similarity search | LLM reasoning over tree |
| Context | Fragmented chunks | Full pages with structure |
| Accuracy | Chunk boundary issues | Preserves document context |
| Infrastructure | Complex (VectorDB + Embeddings) | Simple API call |

## Tech Stack

- Java 17+
- Spring Boot 3.3.5
- Spring WebFlux (WebClient for async HTTP)
- PageIndex API (reasoning-based document retrieval)

## Project Structure

```
src/main/java/com/example/vectorlessrag/
└── VectorlessRagApplication.java    ← All functionality in one file!

src/main/resources/
└── application.properties           ← Configuration
```

## References

- [PageIndex Documentation](https://docs.pageindex.ai/)
- [PageIndex API Reference](https://docs.pageindex.ai/endpoints)
- [PageIndex Developer Dashboard](https://dash.pageindex.ai/)
