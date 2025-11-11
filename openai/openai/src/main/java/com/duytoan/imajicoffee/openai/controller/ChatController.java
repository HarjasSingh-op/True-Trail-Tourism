package com.duytoan.imajicoffee.openai.controller;

import com.duytoan.imajicoffee.openai.dto.TrailDto;
import com.duytoan.imajicoffee.openai.dto.UserProfileDto;
import com.duytoan.imajicoffee.openai.service.IChatService;
import com.duytoan.imajicoffee.openai.service.ISatelliteDataService;
import com.duytoan.imajicoffee.openai.service.impl.TrailLoaderService;
import com.duytoan.imajicoffee.openai.service.trail.TrailReader;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ChatController {

    private final IChatService chatService;
    private final TrailLoaderService trailLoaderService;
    private final ISatelliteDataService satelliteDataService;

    @GetMapping("/trail")
    public void getTrails(){
        System.out.println(trailLoaderService.getTrails());
    }


    @PostMapping("/trail-helper")
    public ResponseEntity<Map<String, Object>> getTrailAdvice(@RequestBody UserProfileDto user) {

        var trails = trailLoaderService.getTrails();
        // Filter accessible hiking trails
        String filtered = trails.stream()
                .filter(t -> t.isAccessible() && t.getSummerType() != null &&
                        t.getSummerType().toLowerCase().contains("hiking"))
                .limit(5)
                .map(t -> String.format("- %s (Surface: %s, Width: %.1f m, Length: %.1f m)",
                        t.getAltName(), t.getSurface(), t.getWidth(), t.getLength()))
                .collect(Collectors.joining("\n"));

        String prompt = """
                User Profile:
                - Name: %s (%s years old)
                - Fitness: %s
                - Hiking Experience: %s
                - Difficulty Preference: %s
                - Trail Type: %s, Terrain: %s
                - Weather Tolerance: %s
                - Scenery: %s
                - Pets: %s, Children: %s
                - Date: %s at %s

                Available Trails (accessible and hiking-ready):
                %s

                Task:
                Recommend 5 trails from the list above that best match the user's ability, comfort, safety, and interests.
                Provide reasons for each recommendation.
                """.formatted(
                user.getFullName(),
                user.getAge(),
                user.getFitnessLevel(),
                user.getHikingExperience(),
                user.getDifficultyPreference(),
                user.getTrailType(),
                user.getTerrainType(),
                user.getWeatherTolerance(),
                user.getSceneryPreferences(),
                user.getHikingWithPets() ? "Yes" : "No",
                user.getHikingWithChildren() ? "Yes" : "No",
                user.getHikingDate(),
                user.getPreferredTime(),
                filtered
        );
        // Environment effect the trail
        TrailDto representative = trails.stream()
                .filter(t -> t.getLatitude() != null && t.getLongitude() != null)
                .findFirst()
                .orElse(null);

        String satelliteSummary = "No satellite data available";
        if (representative != null) {
            satelliteSummary = satelliteDataService.getEnvironmentalSummary(
                    representative.getLatitude(),
                    representative.getLongitude(),
                    user.getHikingDate()
            );
        }

        prompt += "\n\n=== Satellite Observations ===\n" + satelliteSummary;
        return ResponseEntity.ok(chatService.getTrailRecommend(prompt));
    }
}
