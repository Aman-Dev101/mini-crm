package com.aman.minicrm.service;

import com.aman.minicrm.dto.ActivityCreateRequest;
import com.aman.minicrm.dto.ActivityResponse;
import com.aman.minicrm.dto.ActivityUpdateRequest;
import com.aman.minicrm.dto.PageResponse;
import com.aman.minicrm.entity.Activity;
import com.aman.minicrm.entity.ActivityType;
import com.aman.minicrm.entity.Deal;
import com.aman.minicrm.exception.ResourceNotFoundException;
import com.aman.minicrm.repository.ActivityRepository;
import com.aman.minicrm.repository.DealRepository;
import com.aman.minicrm.security.AccessControl;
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
    private final AccessControl access;

    public ActivityService(ActivityRepository activities, DealRepository deals, AccessControl access) {
        this.activities = activities;
        this.deals = deals;
        this.access = access;
    }

    @Transactional(readOnly = true)
    public PageResponse<ActivityResponse> timeline(Long dealId, int page, int size) {
        findDeal(dealId); // checks that the deal exists and the caller may see it
        Sort newestFirst = Sort.by(Sort.Direction.DESC, "activityDate").and(Sort.by(Sort.Direction.DESC, "id"));
        Page<Activity> result = activities.findByDealId(dealId, PageRequest.of(page, size, newestFirst));
        return new PageResponse<>(
                result.getContent().stream().map(ActivityResponse::from).toList(),
                page, size, result.getTotalElements(), result.getTotalPages());
    }

    @Transactional
    public ActivityResponse add(Long dealId, ActivityCreateRequest request) {
        Deal deal = findDeal(dealId);
        checkNotes(request.type(), request.notes());

        Activity activity = new Activity();
        activity.setDeal(deal);
        activity.setUser(access.currentUserEntity()); // the logged-in user, taken from the token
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
        activities.delete(find(id));
    }

    private Deal findDeal(Long dealId) {
        String notFound = "Deal " + dealId + " not found";
        Deal deal = deals.findById(dealId).orElseThrow(() -> new ResourceNotFoundException(notFound));
        access.requireAccess(deal.getOwner().getId(), notFound);
        return deal;
    }

    private Activity find(Long id) {
        String notFound = "Activity " + id + " not found";
        Activity activity = activities.findById(id).orElseThrow(() -> new ResourceNotFoundException(notFound));
        access.requireAccess(activity.getDeal().getOwner().getId(), notFound);
        return activity;
    }

    private void checkNotes(ActivityType type, String notes) {
        if (type == ActivityType.NOTE && (notes == null || notes.isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A note must have text");
        }
    }
}