package com.duytoan.imajicoffee.openai.dto;

import com.duytoan.imajicoffee.openai.enums.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Getter
@Setter
@ToString
public class UserProfileDto {
    private String fullName;
    private String age;
    private LocalDate hikingDate;
    private LocalTime preferredTime;
    private HikingExperience hikingExperience;

    private FitnessLevel fitnessLevel;
    private HealthStatus healthStatus;
    private String medicalConditions;
    private Double maxDistance;
    private HikingPace hikingPace;
    private ElevationTolerance elevationTolerance;
    private String physicalLimitations;

    private DifficultyPreference difficultyPreference;
    private TrailType trailType;
    private TerrainType terrainType;
    private List<SceneryPreference> sceneryPreferences;
    private List<TrailFeatures> trailFeatures;

    private GroupSize groupSize;
    private Boolean hikingWithChildren;
    private Boolean hikingWithPets; // TODO change form directly
    private ExpectedDuration expectedDuration;
    private String childrenAges;
    private ParkingNeeds parkingNeeds;
    private Boolean restroomRequired; // TODO change form directly to boolean

    private WeatherTolerance weatherTolerance;
    private SunExposurePreference sunExposurePreference;
    private Boolean cellServiceRequired; // TODO change to boolean
    private CrowdingPreference crowdingPreference;

    private PhotographyInterest photographyInterest;
    private WildlifeViewing wildlifeViewing;


}
