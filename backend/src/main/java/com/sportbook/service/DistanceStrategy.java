package com.sportbook.service;

import com.sportbook.domain.GeoLocation;

public interface DistanceStrategy {

    double distance(GeoLocation from, GeoLocation to);
}
