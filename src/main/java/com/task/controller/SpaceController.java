package com.task.controller;

import com.task.service.IngestionService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/space")
public class SpaceController {
    private IngestionService ingestionService;

    public SpaceController(IngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }
    @Operation(summary = "Accepts an ID and processes it per minute")
    @GetMapping("/accept")
    public ResponseEntity<String> accept(@RequestParam String id,
                                         @RequestParam(required = false) String endpoint) {
        try{
            ingestionService.process(id, endpoint);
            return ResponseEntity.ok("ok");
        } catch (Exception ex) {
            return ResponseEntity.ok("failed");
        }
        }
    }

