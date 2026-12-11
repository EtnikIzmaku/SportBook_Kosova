package com.sportbook.presentation.facility.controller;

import com.sportbook.business.facility.model.Facility;
import com.sportbook.business.facility.model.FacilityStatus;
import com.sportbook.business.facility.model.GeoLocation;
import com.sportbook.business.facility.service.FacilityService;
import com.sportbook.common.security.CurrentUser;
import com.sportbook.presentation.facility.dto.FacilityRequest;
import com.sportbook.presentation.facility.dto.FacilityResponse;
import com.sportbook.presentation.facility.dto.ReviewDecisionRequest;
import com.sportbook.presentation.facility.dto.StatusRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/facilities")
public class FacilityController {

    private final FacilityService facilityService;
    private final CurrentUser currentUser;

    public FacilityController(FacilityService facilityService, CurrentUser currentUser) {
        this.facilityService = facilityService;
        this.currentUser = currentUser;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FacilityResponse registerFacility(@Valid @RequestBody FacilityRequest request) {
        Facility facility = facilityService.registerFacility(currentUser.getCurrentUser(), request.name(),
                request.description(), request.address(), request.city(),
                new GeoLocation(request.latitude(), request.longitude()));
        return FacilityResponse.from(facility);
    }

    @PutMapping("/{facilityID}")
    public FacilityResponse updateFacility(@PathVariable int facilityID,
                                           @Valid @RequestBody FacilityRequest request) {
        Facility facility = facilityService.updateFacility(currentUser.getCurrentUser(), facilityID,
                request.name(), request.description(), request.address(), request.city(),
                new GeoLocation(request.latitude(), request.longitude()));
        return FacilityResponse.from(facility);
    }

    @PostMapping("/{facilityID}/review")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reviewFacility(@PathVariable int facilityID, @RequestBody ReviewDecisionRequest request) {
        facilityService.reviewFacility(currentUser.getCurrentUser(), facilityID, request.approved());
    }

    @PatchMapping("/{facilityID}/status")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeFacilityStatus(@PathVariable int facilityID, @Valid @RequestBody StatusRequest request) {
        facilityService.changeFacilityStatus(currentUser.getCurrentUser(), facilityID,
                FacilityStatus.valueOf(request.status()));
    }
}
