package com.duytoan.imajicoffee.openai.service.impl;

import com.duytoan.imajicoffee.openai.service.IAnimalDataService;
import org.springframework.stereotype.Service;

@Service
public class AnimalDataService implements IAnimalDataService {
    @Override
    public String getAnimalAlert(String region) {
        // Could use local wildlife datasets, or your own manual list
        return "Increased moose activity reported in lowland areas";
    }
}
