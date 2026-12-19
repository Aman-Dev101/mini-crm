package com.aman.minicrm.controller;

import com.aman.minicrm.dto.ActivityCreateRequest;
import com.aman.minicrm.dto.ActivityResponse;
import com.aman.minicrm.dto.ActivityUpdateRequest;
import com.aman.minicrm.dto.PageResponse;
import com.aman.minicrm.service.ActivityService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
public class ActivityController {

    private final ActivityService service;

    public ActivityController(ActivityService service) {
        this.service = service;
    }

    @GetMapping("/api/deals/{dealId}/activities")
    public PageResponse<ActivityResponse> timeline(
            @PathVariable Long dealId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return service.timeline(dealId, Math.max(page, 0), Math.min(Math.max(size, 1), 100));
    }

    @PostMapping("/api/deals/{dealId}/activities")
    @ResponseStatus(HttpStatus.CREATED)
    public ActivityResponse add(@PathVariable Long dealId, @Valid @RequestBody ActivityCreateRequest request) {
        return service.add(dealId, request);
    }

    @PutMapping("/api/activities/{id}")
    public ActivityResponse update(@PathVariable Long id, @Valid @RequestBody ActivityUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/api/activities/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}