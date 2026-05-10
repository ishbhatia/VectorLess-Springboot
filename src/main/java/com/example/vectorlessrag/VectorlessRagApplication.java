package com.example.vectorlessrag;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Duration;
import java.util.*;

/**
 * Vectorless RAG with PageIndex — No VectorDB, No Chunking, No Embeddings.
 */
@SpringBootApplication
@RestController
@RequestMapping("/api")
public class VectorlessRagApplication {

    @Value("${pageindex.api.key}")
    private String apiKey;

    private static final String BASE_URL = "https://api.pageindex.ai";

    public static void main(String[] args) {
        SpringApplication.run(VectorlessRagApplication.class, args);
    }

    private WebClient client() {
        return WebClient.builder()
                .baseUrl(BASE_URL)
                .defaultHeader("api_key", apiKey)
                .codecs(c -> c.defaultCodecs().maxInMemorySize(50 * 1024 * 1024))
                .build();
    }

    // Upload a PDF via multipart form
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> upload(@RequestParam("file") MultipartFile file) throws IOException {
        byte[] fileBytes = file.getBytes();
        String fileName = file.getOriginalFilename();
        return doUpload(fileBytes, fileName);
    }

    // Upload a PDF by providing a local file path (easier for testing)
    @PostMapping("/upload-by-path")
    public ResponseEntity<Map<String, Object>> uploadByPath(@RequestBody Map<String, String> body) throws IOException {
        String filePath = body.get("file_path");
        File pdfFile = new File(filePath);
        if (!pdfFile.exists()) {
            return ResponseEntity.badRequest().body(Map.of("error", "File not found: " + filePath));
        }
        byte[] fileBytes = Files.readAllBytes(pdfFile.toPath());
        String fileName = pdfFile.getName();
        return doUpload(fileBytes, fileName);
    }

    private ResponseEntity<Map<String, Object>> doUpload(byte[] fileBytes, String fileName) {
        MultipartBodyBuilder body = new MultipartBodyBuilder();
        body.part("file", new ByteArrayResource(fileBytes) {
            @Override public String getFilename() { return fileName; }
        }).contentType(MediaType.APPLICATION_PDF);

        try {
            Map response = client().post()
                    .uri("/doc/")
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(BodyInserters.fromMultipartData(body.build()))
                    .retrieve().bodyToMono(Map.class)
                    .block(Duration.ofSeconds(60));

            return ResponseEntity.ok(Map.of(
                    "doc_id", response.get("doc_id"),
                    "message", "Uploaded! Check status at GET /api/status/" + response.get("doc_id")
            ));
        } catch (WebClientResponseException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .body(Map.of("error", e.getResponseBodyAsString(), "status", e.getStatusCode().value()));
        }
    }

    // Check document processing status
    @GetMapping("/status/{docId}")
    public ResponseEntity<Map> status(@PathVariable String docId) {
        try {
            Map response = client().get()
                    .uri("/doc/{docId}/metadata", docId)
                    .retrieve().bodyToMono(Map.class)
                    .block(Duration.ofSeconds(30));
            return ResponseEntity.ok(response);
        } catch (WebClientResponseException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .body(Map.of("error", e.getResponseBodyAsString()));
        }
    }

    // Ask a question — Vectorless RAG via tree-based reasoning
    @PostMapping("/ask")
    public ResponseEntity<Map<String, Object>> ask(@RequestBody AskRequest req) {
        Map<String, Object> chatBody = new HashMap<>();
        if (req.docId != null) chatBody.put("doc_id", req.docId);
        chatBody.put("messages", List.of(Map.of("role", "user", "content", req.question)));
        chatBody.put("stream", false);

        try {
            Map response = client().post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(chatBody)
                    .retrieve().bodyToMono(Map.class)
                    .block(Duration.ofSeconds(120));

            String answer = "";
            try {
                List<Map> choices = (List<Map>) response.get("choices");
                Map message = (Map) choices.get(0).get("message");
                answer = (String) message.get("content");
            } catch (Exception e) {
                answer = "Error extracting answer";
            }

            return ResponseEntity.ok(Map.of("answer", answer, "question", req.question));
        } catch (WebClientResponseException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .body(Map.of("error", e.getResponseBodyAsString()));
        }
    }

    record AskRequest(String question, @com.fasterxml.jackson.annotation.JsonProperty("doc_id") String docId) {}
}
