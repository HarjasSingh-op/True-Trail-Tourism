package com.duytoan.imajicoffee.openai.service;

import java.time.LocalDate;

public interface ISatelliteDataService {
    String getEnvironmentalSummary(double lat, double lon, LocalDate date);
    double[] getCoordinatesFromName(String locationName);
}
