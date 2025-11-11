package com.duytoan.imajicoffee.openai.service.impl;

import com.duytoan.imajicoffee.openai.dto.TrailDto;
import com.duytoan.imajicoffee.openai.service.ITrailLoaderService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.*;

@Getter
@Service
@Slf4j
public class TrailLoaderService implements ITrailLoaderService {

    private List<TrailDto> cachedTrails = Collections.emptyList();

    @PostConstruct
    public void init() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            // ✅ Load coordinates JSON (list)
            InputStream coordStream = getClass().getResourceAsStream("/data/trail_coordinates.json");

            Map<String, double[]> coordsMap = new HashMap<>();
            if (coordStream != null) {
                List<Map<String, String>> coordsList = mapper.readValue(coordStream, new TypeReference<>() {});
                for (Map<String, String> entry : coordsList) {
                    String name = entry.get("altName");
                    if (name != null && entry.get("lat") != null && entry.get("lon") != null) {
                        coordsMap.put(
                                name.trim(),
                                new double[]{
                                        Double.parseDouble(entry.get("lat")),
                                        Double.parseDouble(entry.get("lon"))
                                }
                        );
                    }
                }
                log.info("Loaded {} coordinate entries", coordsMap.size());
            } else {
                log.warn("No coordinate file found in /data/");
            }

            // ✅ Load trails.csv
            InputStream csvStream = getClass().getResourceAsStream("/data/trails.csv");
            if (csvStream == null) {
                log.error("trails.csv not found in /data/");
                return;
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(csvStream));
            List<TrailDto> trails = new ArrayList<>();
            String line;
            boolean header = true;

            while ((line = reader.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }

                String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                if (parts.length < 44) continue;

                TrailDto t = new TrailDto();
                t.setAltName(parts[38]);
                t.setAccessible("1".equals(parts[11]) || "true".equalsIgnoreCase(parts[11]));
                t.setWidth(parseDouble(parts[12]));
                t.setSurface(parts[30]);
                t.setWinterType(parts[41]);
                t.setSummerType(parts[40]);
                t.setComments(parts[23]);
                t.setUrl(parts[28]);
                t.setLength(parseDouble(parts[44]));

                // ✅ match coordinates by altName
                double[] latlon = coordsMap.get(t.getAltName());
                if (latlon != null) {
                    t.setLatitude(latlon[0]);
                    t.setLongitude(latlon[1]);
                } else {
                    t.setLatitude(null);
                    t.setLongitude(null);
                }

                trails.add(t);
            }

            cachedTrails = trails;
            log.info("Loaded {} trails from CSV", cachedTrails.size());

        } catch (Exception e) {
            log.error("Failed to load trails: {}", e.getMessage(), e);
        }
    }

    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception e) {
            return 0.0;
        }
    }

    @Override
    public List<TrailDto> getTrails() {
        return cachedTrails;
    }
}
