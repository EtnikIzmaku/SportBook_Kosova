package com.sportbook.business.facility.service;

import com.sportbook.business.facility.model.GeoLocation;

public interface DistanceStrategy {

    double distance(GeoLocation from, GeoLocation to);
}
