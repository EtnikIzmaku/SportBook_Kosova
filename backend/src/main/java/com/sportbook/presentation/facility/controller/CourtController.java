package com.sportbook.presentation.facility.controller;

import com.sportbook.business.facility.model.Court;
import com.sportbook.business.facility.model.CourtStatus;
import com.sportbook.business.facility.model.GeoLocation;
import com.sportbook.business.facility.service.CourtService;
import com.sportbook.common.security.CurrentUser;
import com.sportbook.presentation.facility.dto.CourtRequest;
import com.sportbook.presentation.facility.dto.CourtResponse;
import com.sportbook.presentation.facility.dto.CourtSearchRequest;
import com.sportbook.presentation.facility.dto.CourtSearchResponse;
import com.sportbook.presentation.facility.dto.SportResponse;
import com.sportbook.presentation.facility.dto.StatusChangeResponse;
import com.sportbook.presentation.facility.dto.StatusRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class CourtController {

    private final CourtService courtService;
    private final CurrentUser currentUser;

    public CourtController(CourtService courtService, CurrentUser currentUser) {
        this.courtService = courtService;
        this.currentUser = currentUser;
    }

    @PostMapping("/facilities/{facilityID}/courts")
    @ResponseStatus(HttpStatus.CREATED)
    public CourtResponse addCourt(@PathVariable int facilityID, @Valid @RequestBody CourtRequest request) {
        Court court = courtService.addCourt(currentUser.getCurrentUser(), facilityID, request.sportID(),
                request.name(), request.capacity(), request.surfaceType(), request.isIndoor());
        return CourtResponse.from(court);
    }

    @GetMapping("/facilities/{facilityID}/courts")
    public List<CourtResponse> getFacilityCourts(@PathVariable int facilityID) {
        return courtService.getFacilityCourts(currentUser.getCurrentUser(), facilityID).stream()
                .map(CourtResponse::from)
                .toList();
    }

    @PutMapping("/courts/{courtID}/status")
    public StatusChangeResponse changeCourtStatus(@PathVariable int courtID,
                                                  @Valid @RequestBody StatusRequest request) {
        boolean hasActiveBookings = courtService.changeCourtStatus(currentUser.getCurrentUser(), courtID,
                CourtStatus.valueOf(request.status()));
        return new StatusChangeResponse(request.status(), hasActiveBookings);
    }

    @GetMapping("/courts/search")
    public List<CourtSearchResponse> searchCourts(@Valid @ModelAttribute CourtSearchRequest request) {
        return courtService.searchCourts(request.sportID(), request.city(),
                        new GeoLocation(request.latitude(), request.longitude())).stream()
                .map(CourtSearchResponse::from)
                .toList();
    }

    @GetMapping("/courts/{courtID}")
    public CourtResponse getCourtDetails(@PathVariable int courtID) {
        return courtService.getCourtDetails(courtID)
                .map(CourtResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Court not found: " + courtID));
    }

    @GetMapping("/sports")
    public List<SportResponse> getSports() {
        return courtService.getSports().stream()
                .map(SportResponse::from)
                .toList();
    }
}
