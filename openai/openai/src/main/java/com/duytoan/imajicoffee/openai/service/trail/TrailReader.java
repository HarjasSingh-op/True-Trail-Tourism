package com.duytoan.imajicoffee.openai.service.trail;

import com.duytoan.imajicoffee.openai.dto.TrailDto;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Service
@Slf4j
public class TrailReader {

    private List<TrailDto> cachedTrails = Collections.emptyList();

    @PostConstruct
    public void init() {
        List<TrailDto> trails = new ArrayList<>();

        try (var inputStream = getClass().getResourceAsStream("/data/trails.csv");
             var reader = new BufferedReader(new InputStreamReader(inputStream))) {

            String line;
            boolean first = true;
            while ((line = reader.readLine()) != null) {
                if (first) { first = false; continue; } // skip header

                String[] parts = line.split(",", -1); // keep empty values
                if (parts.length < 45) continue; // skip malformed rows

                TrailDto t = new TrailDto();
                t.setAltName(parts[1]);
                t.setAccessible("1".equals(parts[11]) || "true".equalsIgnoreCase(parts[11]));
                t.setWidth(parseDouble(parts[12]));
                t.setSurface(parts[29]);
                t.setWinterType(parts[33]);
                t.setSummerType(parts[39]);
                t.setComments(parts[23]);
                t.setUrl(parts[28]);
                t.setLength(parseDouble(parts[43]));

                trails.add(t);
            }

            cachedTrails = trails;
            log.info("Loaded {} trails from CSV", trails.size());

        } catch (Exception e) {
            log.error("Failed to load trail data: {}", e.getMessage());
        }
    }

    private double parseDouble(String val) {
        try { return Double.parseDouble(val); } catch (Exception e) { return 0.0; }
    }
}
