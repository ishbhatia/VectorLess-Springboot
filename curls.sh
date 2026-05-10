## 1. Upload PDF
curl -X POST http://localhost:8080/api/upload -H "Content-Type: multipart/form-data" -F "file=@/Users/ishantbhatia/Downloads/IshantBhatia.pdf"

## 2. Check Status (replace pi-xxx with doc_id from step 1)
curl http://localhost:8080/api/status/pi-xxx

## 3. Ask Question (replace pi-xxx with doc_id from step 1)
curl -X POST http://localhost:8080/api/ask -H "Content-Type: application/json" -d '{"question": "What is this document about?", "doc_id": "pi-xxx"}'
