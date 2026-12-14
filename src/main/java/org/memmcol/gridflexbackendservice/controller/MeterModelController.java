package org.memmcol.gridflexbackendservice.controller;


import jakarta.validation.Valid;
import org.memmcol.gridflexbackendservice.model.meterModel.MeterModel;
import org.memmcol.gridflexbackendservice.model.meterModel.MeterModelRequest;
import org.memmcol.gridflexbackendservice.service.meterModel.MeterModelService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/meter-model/service")
public class MeterModelController {

    private final MeterModelService meterModelService;

    public MeterModelController(MeterModelService meterModelService) {
        this.meterModelService = meterModelService;
    }

    @PostMapping("/create")
    public ResponseEntity<?> create(
            @Valid @RequestBody MeterModelRequest request) {

        Map<String, Object> response = meterModelService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/update")
    public ResponseEntity<?> update(
            @RequestParam UUID id,
            @Valid @RequestBody MeterModelRequest request) {

        return ResponseEntity.ok(meterModelService.update(id, request));
    }

    @GetMapping("/single")
    public ResponseEntity<Map<String, Object>> getSingle(
            @RequestParam UUID id) {

        return ResponseEntity.ok(meterModelService.getById(id));
    }

    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAll() {
        return ResponseEntity.ok(meterModelService.getAll());
    }


}

