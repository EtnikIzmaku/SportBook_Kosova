package com.sportbook.business.facility.service;

import com.sportbook.business.facility.model.Court;
import com.sportbook.business.facility.model.CourtSearchResult;
import com.sportbook.business.facility.model.CourtStatus;
import com.sportbook.business.facility.model.GeoLocation;
import com.sportbook.business.facility.model.Sport;
import com.sportbook.common.security.User;
import java.util.List;
import java.util.Optional;

public interface CourtService {

    Court addCourt(User owner, int facilityID, int sportID, String name, int capacity, String surfaceType,
                   boolean isIndoor);

    boolean changeCourtStatus(User owner, int courtID, CourtStatus status);

    List<Court> getFacilityCourts(User owner, int facilityID);

    List<CourtSearchResult> searchCourts(int sportID, String city, GeoLocation from);

    Optional<Court> getCourtDetails(int courtID);

    List<Sport> getSports();
}
