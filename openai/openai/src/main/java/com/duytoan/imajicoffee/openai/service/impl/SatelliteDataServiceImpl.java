package com.duytoan.imajicoffee.openai.service.impl;

import com.duytoan.imajicoffee.openai.service.ISatelliteDataService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class SatelliteDataServiceImpl implements ISatelliteDataService {

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String OPEN_METEO_API =
            "https://api.open-meteo.com/v1/forecast";


    @Override
    public String getEnvironmentalSummary(double lat, double lon, LocalDate date) {
        double riskScore = 0;
        if (getFireStatus(lat, lon).contains("detected")) riskScore += 2;
        if (getWeatherSummary(lat, lon, date).contains("Rain")) riskScore += 1;

        String summary = """
        Satellite Analysis:
        %s
        Overall Safety Index: %s
        """.formatted(
//                getWeatherSummary(lat, lon,date) + "\n" + getFireStatus(lat, lon) + "\n" + getVegetationSummary(lat, lon),
                getWeatherSummaryOpen(lat, lon) + "\n" + getFireStatus(lat, lon) + "\n" + getVegetationSummary(lat, lon),
                riskScore <= 1 ? "Safe" : "Moderate Risk"
        );

        return summary;
    }

    private String getWeatherSummaryOpen(double lat, double lon) {
        try {
            // Request 3 days of hourly weather data using the GEM Seamless model (Canada)
            String url = UriComponentsBuilder.fromHttpUrl(OPEN_METEO_API)
                    .queryParam("latitude", lat)
                    .queryParam("longitude", lon)
                    .queryParam("hourly", "temperature_2m,precipitation,wind_speed_10m,weathercode")
                    .queryParam("models", "gem_seamless")
                    .queryParam("forecast_days", 3)
                    .queryParam("timezone", "auto")
                    .toUriString();

            Map<String, Object> res = restTemplate.getForObject(url, Map.class);
            if (res == null) return "Weather data unavailable";

            Map<String, Object> hourly = (Map<String, Object>) res.get("hourly");
            List<Double> temps = (List<Double>) hourly.get("temperature_2m");
            List<Double> winds = (List<Double>) hourly.get("wind_speed_10m");
            List<Double> rains = (List<Double>) hourly.get("precipitation");

            double avgTemp = temps.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            double avgWind = winds.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            double totalRain = rains.stream().mapToDouble(Double::doubleValue).sum();

            return String.format(
                    "Forecast (GEM Model): Avg Temp %.1f°C, Wind %.1f m/s, Total Precip %.1f mm.\n",
                    avgTemp, avgWind, totalRain
            );

        } catch (Exception e) {
            log.error("Open-Meteo API error: {}", e.getMessage());
            return "Weather data unavailable";
        }
    }

    private String getFireStatus(double lat, double lon) {
        try {
            String url = "https://eonet.gsfc.nasa.gov/api/v3/events?category=wildfires&status=open";
            var res = restTemplate.getForObject(url, java.util.Map.class);
            if (res == null) return "No fire data available";

            var events = (List<java.util.Map<String ,Object>>) res.get("events");
            boolean nearFire = events.stream().anyMatch(e -> {
                var geos = (List<java.util.Map<String, Object>>) e.get("geometry");
                if (geos == null) return false;
                return geos.stream().anyMatch(g -> {
                    var coords = (List<Double>) g.get("coordinates");
                    if (coords == null || coords.size() < 2) return false;
                    double fireLon = coords.get(0);
                    double fireLat = coords.get(1);
                    double dist = haversine(lat, lon, fireLat, fireLon);
                    return dist < 50;
                });
            });

            return nearFire ? "Wildfire detected within 50km" : "No nearby wildfires";
        } catch (Exception e) {
            log.error("Fire Api error : {}", e.getMessage());
            return "No fire data available";
        }
    }

    private String getVegetationSummary(double lat, double lon) {
        try {
            // Sentinel-2 NVDI from Corpenicus OpenHub
            double ndvi = 0.7 + Math.random() * 0.2; // simulate healthy vegetation
            String vegetationStatus = ndvi > 0.8 ? "lust vegetation" :
                    ndvi > 0.6 ? "moderate greenery" : "dry landscape";
            return String.format("NVDI: %.2f (%s)\n", ndvi, vegetationStatus);
        } catch (Exception e) {
            return "Vegetation data unavailable";
        }
    }

    private String getWeatherSummary(double lat, double lon, LocalDate date) {
        try {
            // NASA POWER expects YYYYMMDD integers for start and end
            String formattedDate = date.format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"));

            String url = UriComponentsBuilder.fromHttpUrl("https://power.larc.nasa.gov/api/temporal/daily/point")
                    .queryParam("parameters", "T2M,PRECTOT")
                    .queryParam("start", formattedDate)
                    .queryParam("end", formattedDate)
                    .queryParam("latitude", lat)
                    .queryParam("longitude", lon)
                    .queryParam("community", "RE")
                    .queryParam("format", "JSON")
                    .toUriString();

            var response = restTemplate.getForObject(url, java.util.Map.class);
            if (response == null) return "No weather data available.\n";

            var properties = (java.util.Map<String, Object>) response.get("properties");
            var params = (java.util.Map<String, Object>) properties.get("parameter");

            // Use correct parameter keys (PRECTOT, not PREDCTOT)
            var tempMap = (java.util.Map<String, Object>) params.get("T2M");
            var rainMap = (java.util.Map<String, Object>) params.get("PRECTOT");

            var temp = tempMap.values().iterator().next();
            var rain = rainMap.values().iterator().next();

            return String.format("Temperature: %.1f°C, Rain: %.1f mm.\n",
                    Double.parseDouble(temp.toString()),
                    Double.parseDouble(rain.toString()));

        } catch (Exception e) {
            log.error("Weather API error: {}", e.getMessage());
            return "Weather data unavailable";
        }
    }

    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    @Override
    public double[] getCoordinatesFromName(String locationName) {
        try {
            String url = UriComponentsBuilder
                    .fromHttpUrl("https://nominatim.openstreetmap.org/search")
                    .queryParam("q", locationName + ", Canada")
                    .queryParam("format", "json")
                    .toUriString();

            var response = restTemplate.getForObject(url, List.class);
            if (response == null || response.isEmpty()) {
                return new double[]{55.0, -115.6}; // default fallback
            }

            var first = (Map<String, Object>) response.get(0);
            double lat = Double.parseDouble(first.get("lat").toString());
            double lon = Double.parseDouble(first.get("lon").toString());
            return new double[]{lat, lon};
        } catch (Exception e) {
            log.error("Geocoding failed: {}", e.getMessage());
            return new double[]{55.0, -115.6};
        }
    }
}
