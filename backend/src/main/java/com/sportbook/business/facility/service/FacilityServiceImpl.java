package com.sportbook.business.facility.service;

import com.sportbook.business.facility.model.Facility;
import com.sportbook.business.facility.model.FacilityStatus;
import com.sportbook.business.facility.model.GeoLocation;
import com.sportbook.common.security.User;
import com.sportbook.data.facility.mapper.FacilityMapper;
import com.sportbook.data.facility.repository.FacilityRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FacilityServiceImpl implements FacilityService {

    private final FacilityRepository facilityRepository;
    private final FacilityMapper facilityMapper;

    public FacilityServiceImpl(FacilityRepository facilityRepository, FacilityMapper facilityMapper) {
        this.facilityRepository = facilityRepository;
        this.facilityMapper = facilityMapper;
    }

    @Override
    @Transactional
    public Facility registerFacility(User owner, String name, String description, String address, String city,
                                     GeoLocation location) {
        if (!owner.hasRole(User.OWNER)) {
            throw new AccessDeniedException("Only an owner can register a facility");
        }
        return save(new Facility(owner.userID(), name, description, address, city, location));
    }

    @Override
    @Transactional
    public Facility updateFacility(User owner, int facilityID, String name, String description, String address,
                                   String city, GeoLocation location) {
        Facility facility = findFacility(facilityID);
        checkOwner(owner, facility);
        facility.updateDetails(name, description, address, city, location);
        return save(facility);
    }

    @Override
    @Transactional
    public void reviewFacility(User admin, int facilityID, boolean approved) {
        checkAdmin(admin);
        Facility facility = findFacility(facilityID);
        if (approved) {
            facility.approve();
        } else {
            facility.reject();
        }
        save(facility);
    }

    @Override
    @Transactional
    public void changeFacilityStatus(User user, int facilityID, FacilityStatus status) {
        Facility facility = findFacility(facilityID);
        switch (status) {
            case INACTIVE -> {
                if (!user.hasRole(User.ADMIN)) {
                    checkOwner(user, facility);
                }
                facility.deactivate();
            }
            case PENDING -> {
                checkOwner(user, facility);
                facility.reactivate();
            }
            default -> throw new IllegalArgumentException("Status cannot be set directly: " + status);
        }
        save(facility);
    }

    @Override
    @Transactional
    public void updateAverageRating(int facilityID, BigDecimal avgRating) {
        Facility facility = findFacility(facilityID);
        facility.updateAverageRating(avgRating);
        save(facility);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Facility> getFacilitiesByStatus(User admin, FacilityStatus status) {
        checkAdmin(admin);
        return facilityRepository.findByStatus(status.name()).stream()
                .map(facilityMapper::toModel)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Facility> getFacilitiesByOwner(User owner) {
        return facilityRepository.findByOwnerID(owner.userID()).stream()
                .map(facilityMapper::toModel)
                .toList();
    }

    private Facility findFacility(int facilityID) {
        return facilityRepository.findById(facilityID)
                .map(facilityMapper::toModel)
                .orElseThrow(() -> new IllegalArgumentException("Facility not found: " + facilityID));
    }

    private void checkOwner(User user, Facility facility) {
        if (!facility.isOwnedBy(user.userID())) {
            throw new AccessDeniedException("Only the owner can change this facility");
        }
    }

    private void checkAdmin(User user) {
        if (!user.hasRole(User.ADMIN)) {
            throw new AccessDeniedException("Only an administrator can review a facility");
        }
    }

    private Facility save(Facility facility) {
        return facilityMapper.toModel(facilityRepository.save(facilityMapper.toEntity(facility)));
    }
}
