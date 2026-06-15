package com.kundansai.nl2sql.controller;

import com.kundansai.nl2sql.dto.QueryRequest;
import com.kundansai.nl2sql.dto.QueryResponse;
import com.kundansai.nl2sql.service.QueryExecutionService;
import com.kundansai.nl2sql.service.SchemaService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Public HTTP surface for the NL2SQL service.
 */
@RestController
@RequestMapping("/api")
public class QueryController {

    private final QueryExecutionService queryExecutionService;
    private final SchemaService schemaService;

    public QueryController(QueryExecutionService queryExecutionService,
                           SchemaService schemaService) {
        this.queryExecutionService = queryExecutionService;
        this.schemaService = schemaService;
    }

    /**
     * Convert a natural-language question to SQL, execute it, and return the rows.
     */
    @PostMapping("/query")
    public ResponseEntity<QueryResponse> query(@Valid @RequestBody QueryRequest request) {
        return ResponseEntity.ok(queryExecutionService.run(request.question()));
    }

    /**
     * Return the schema the model is grounded on — useful for debugging prompts.
     */
    @GetMapping("/schema")
    public ResponseEntity<Map<String, String>> schema() {
        return ResponseEntity.ok(Map.of("schema", schemaService.describeSchema()));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
