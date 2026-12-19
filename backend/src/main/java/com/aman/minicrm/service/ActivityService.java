package com.aman.minicrm.service;

import com.aman.minicrm.dto.ActivityCreateRequest;
import com.aman.minicrm.dto.ActivityResponse;
import com.aman.minicrm.dto.ActivityUpdateRequest;
import com.aman.minicrm.dto.PageResponse;
import com.aman.minicrm.entity.Activity;
import com.aman.minicrm.entity.ActivityType;
import com.aman.minicrm.entity.Deal;
import com.aman.minicrm.entity.User;
import com.aman.minicrm.exception.ResourceNotFoundException;
import com.aman.minicrm.repository.ActivityRepository;
import com.aman.minicrm.repository.DealRepository;
import com.aman.minicrm.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;

@Service
public class ActivityService {

    private final ActivityRepository activities;
    private final DealRepository deals;
    private final UserRepository users;

    public ActivityService(ActivityRepository activities, DealRepository deals, UserRepository users) {
        this.activities = activities;
        this.deals = deals;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public PageResponse<ActivityResponse> timeline(Long dealId, int page, int size) {
        if (!deals.existsById(dealId)) {
            throw new ResourceNotFoundException("Deal " + dealId + " not found");
        }
        Sort newestFirst = Sort.by(Sort.Direction.DESC, "activityDate").and(Sort.by(Sort.Direction.DESC, "id"));
        Page<Activity> result = activities.findByDealId(dealId, PageRequest.of(page, size, newestFirst));
        return new PageResponse<>(
                result.getContent().stream().map(ActivityResponse::from).toList(),
                page, size, result.getTotalElements(), result.getTotalPages());
    }

    @Transactional
    public ActivityResponse add(Long dealId, ActivityCreateRequest request) {
        Deal deal = deals.findById(dealId)
                .orElseThrow(() -> new ResourceNotFoundException("Deal " + dealId + " not found"));
        User user = users.findById(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException("User " + request.userId() + " not found"));
        checkNotes(request.type(), request.notes());

        Activity activity = new Activity();
        activity.setDeal(deal);
        activity.setUser(user);
        activity.setType(request.type());
        activity.setNotes(request.notes());
        activity.setActivityDate(request.activityDate() == null ? Instant.now() : request.activityDate());
        return ActivityResponse.from(activities.save(activity));
    }

    @Transactional
    public ActivityResponse update(Long id, ActivityUpdateRequest request) {
        Activity activity = find(id);
        checkNotes(request.type(), request.notes());
        activity.setType(request.type());
        activity.setNotes(request.notes());
        if (request.activityDate() != null) {
            activity.setActivityDate(request.activityDate());
        }
        return ActivityResponse.from(activity);
    }

    @Transactional
    public void delete(Long id) {
        if (!activities.existsById(id)) {
            throw new ResourceNotFoundException("Activity " + id + " not found");
        }
        activities.deleteById(id);
    }

    private Activity find(Long id) {
        return activities.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Activity " + id + " not found"));
    }

    private void checkNotes(ActivityType type, String notes) {
        if (type == ActivityType.NOTE && (notes == null || notes.isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A note must have text");
        }
    }
}