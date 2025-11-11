package com.duytoan.imajicoffee.openai.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class TrailDto {
    private String altName;        // Noms_Alt_Names
    private boolean accessible;    // Accessible (1 or 0)
    private double width;          // Width_Largeur_m
    private String surface;        // Surface (can be numeric or text)
    private String summerType;     // Summer_Type_Été
    private String winterType;     // Winter_Type_Hiver
    private String comments;       // Comments_Commentaires
    private String url;            // URL_e
    private double length;
    private Double latitude;
    private Double longitude;
}
