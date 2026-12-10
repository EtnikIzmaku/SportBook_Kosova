package com.sportbook.business.facility.service;

import com.sportbook.business.facility.model.GeoLocation;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class HaversineDistanceStrategy implements DistanceStrategy {

    private static final double EARTH_RADIUS_KM = 6371;

    @Override
    public double distance(GeoLocation from, GeoLocation to) {
        double latitudeDifference = Math.toRadians(to.latitude() - from.latitude());
        double longitudeDifference = Math.toRadians(to.longitude() - from.longitude());
        double a = Math.pow(Math.sin(latitudeDifference / 2), 2)
                + Math.cos(Math.toRadians(from.latitude())) * Math.cos(Math.toRadians(to.latitude()))
                * Math.pow(Math.sin(longitudeDifference / 2), 2);
        return 2 * EARTH_RADIUS_KM * Math.asin(Math.sqrt(a));
    }
}
