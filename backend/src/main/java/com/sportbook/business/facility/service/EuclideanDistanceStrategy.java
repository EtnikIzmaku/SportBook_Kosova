package com.sportbook.business.facility.service;

import com.sportbook.business.facility.model.GeoLocation;
import org.springframework.stereotype.Component;

@Component
public class EuclideanDistanceStrategy implements DistanceStrategy {

    private static final double KM_PER_DEGREE = 111.32;

    @Override
    public double distance(GeoLocation from, GeoLocation to) {
        double latitudeDifference = to.latitude() - from.latitude();
        double longitudeDifference = to.longitude() - from.longitude();
        return Math.hypot(latitudeDifference, longitudeDifference) * KM_PER_DEGREE;
    }
}
