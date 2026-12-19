package com.aman.minicrm.controller;

import com.aman.minicrm.dto.DealRequest;
import com.aman.minicrm.dto.DealResponse;
import com.aman.minicrm.dto.PageResponse;
import com.aman.minicrm.dto.StageChangeRequest;
import com.aman.minicrm.entity.DealStage;
import com.aman.minicrm.service.DealService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/deals")
public class DealController {

    private final DealService service;

    public DealController(DealService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<DealResponse> search(
            @RequestParam(required = false) DealStage stage,
            @RequestParam(required = false) Long accountId,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.search(stage, accountId, search, Math.max(page, 0), Math.min(Math.max(size, 1), 100));
    }

    @GetMapping("/{id}")
    public DealResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DealResponse create(@Valid @RequestBody DealRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public DealResponse update(@PathVariable Long id, @Valid @RequestBody DealRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/stage")
    public DealResponse changeStage(@PathVariable Long id, @Valid @RequestBody StageChangeRequest request) {
        return service.changeStage(id, request.stage());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}