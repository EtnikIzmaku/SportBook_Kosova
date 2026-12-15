package com.sportbook.business.facility.service;

import com.sportbook.business.booking.service.BookingAvailability;
import com.sportbook.business.facility.model.Court;
import com.sportbook.business.facility.model.CourtSearchResult;
import com.sportbook.business.facility.model.CourtStatus;
import com.sportbook.business.facility.model.Facility;
import com.sportbook.business.facility.model.GeoLocation;
import com.sportbook.business.facility.model.Sport;
import com.sportbook.business.payment.service.CourtPricing;
import com.sportbook.common.security.User;
import com.sportbook.data.facility.mapper.CourtMapper;
import com.sportbook.data.facility.mapper.FacilityMapper;
import com.sportbook.data.facility.mapper.SportMapper;
import com.sportbook.data.facility.repository.CourtRepository;
import com.sportbook.data.facility.repository.FacilityRepository;
import com.sportbook.data.facility.repository.SportRepository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CourtServiceImpl implements CourtService {

    private final CourtRepository courtRepository;
    private final FacilityRepository facilityRepository;
    private final SportRepository sportRepository;
    private final CourtMapper courtMapper;
    private final FacilityMapper facilityMapper;
    private final SportMapper sportMapper;
    private final DistanceStrategy distanceStrategy;
    private final BookingAvailability bookingAvailability;
    private final CourtPricing courtPricing;

    public CourtServiceImpl(CourtRepository courtRepository, FacilityRepository facilityRepository,
                            SportRepository sportRepository, CourtMapper courtMapper, FacilityMapper facilityMapper,
                            SportMapper sportMapper, DistanceStrategy distanceStrategy,
                            BookingAvailability bookingAvailability, CourtPricing courtPricing) {
        this.courtRepository = courtRepository;
        this.facilityRepository = facilityRepository;
        this.sportRepository = sportRepository;
        this.courtMapper = courtMapper;
        this.facilityMapper = facilityMapper;
        this.sportMapper = sportMapper;
        this.distanceStrategy = distanceStrategy;
        this.bookingAvailability = bookingAvailability;
        this.courtPricing = courtPricing;
    }

    @Override
    @Transactional
    public Court addCourt(User owner, int facilityID, int sportID, String name, int capacity, String surfaceType,
                          boolean isIndoor) {
        Facility facility = facilityRepository.findById(facilityID)
                .map(facilityMapper::toModel)
                .orElseThrow(() -> new IllegalArgumentException("Facility not found: " + facilityID));
        checkOwner(owner, facility);
        Sport sport = sportRepository.findById(sportID)
                .map(sportMapper::toModel)
                .orElseThrow(() -> new IllegalArgumentException("Sport not found: " + sportID));
        if (name == null || name.isBlank() || capacity <= 0) {
            throw new IllegalArgumentException("A court requires a name and a capacity greater than 0");
        }
        Court court = new Court(facility, sport, name, capacity, surfaceType, isIndoor);
        return courtMapper.toModel(courtRepository.save(courtMapper.toEntity(court)));
    }

    @Override
    @Transactional
    public boolean changeCourtStatus(User owner, int courtID, CourtStatus status) {
        Court court = findCourt(courtID);
        checkOwner(owner, court.getFacility());
        court.changeStatus(status);
        courtRepository.save(courtMapper.toEntity(court));
        if (status == CourtStatus.AVAILABLE) {
            return false;
        }
        return bookingAvailability.hasActiveBookings(courtID, LocalDate.now().atStartOfDay(),
                LocalDate.of(9999, 12, 31).atStartOfDay());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourtSearchResult> searchCourts(int sportID, String city, GeoLocation from) {
        if (sportRepository.findById(sportID).isEmpty()) {
            throw new IllegalArgumentException("Sport not found: " + sportID);
        }
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("A city is required");
        }
        if (from == null || Math.abs(from.latitude()) > 90 || Math.abs(from.longitude()) > 180) {
            throw new IllegalArgumentException("A valid location is required");
        }
        return courtRepository.findBookable(sportID, city).stream()
                .map(courtMapper::toModel)
                .map(court -> new CourtSearchResult(court,
                        distanceStrategy.distance(from, court.getFacility().getLocation()),
                        courtPricing.getCurrentPrice(court.getCourtID())))
                .sorted(Comparator.comparingDouble(CourtSearchResult::distanceKm))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Court> getCourtDetails(int courtID) {
        return courtRepository.findById(courtID).map(courtMapper::toModel);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Sport> getSports() {
        return sportRepository.findAll().stream()
                .map(sportMapper::toModel)
                .sorted(Comparator.comparing(Sport::getName))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Court> getFacilityCourts(User owner, int facilityID) {
        Facility facility = facilityRepository.findById(facilityID)
                .map(facilityMapper::toModel)
                .orElseThrow(() -> new IllegalArgumentException("Facility not found: " + facilityID));
        checkOwner(owner, facility);
        return courtRepository.findByFacilityID(facilityID).stream()
                .map(courtMapper::toModel)
                .toList();
    }

    private Court findCourt(int courtID) {
        return courtRepository.findById(courtID)
                .map(courtMapper::toModel)
                .orElseThrow(() -> new IllegalArgumentException("Court not found: " + courtID));
    }

    private void checkOwner(User user, Facility facility) {
        if (!facility.isOwnedBy(user.userID())) {
            throw new AccessDeniedException("Only the owner of the facility can manage its courts");
        }
    }
}
