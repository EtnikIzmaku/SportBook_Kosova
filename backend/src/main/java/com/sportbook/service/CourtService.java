package com.sportbook.service;

import com.sportbook.domain.Court;
import com.sportbook.domain.CourtSearchResult;
import com.sportbook.domain.CourtStatus;
import com.sportbook.domain.GeoLocation;
import com.sportbook.domain.Sport;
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
