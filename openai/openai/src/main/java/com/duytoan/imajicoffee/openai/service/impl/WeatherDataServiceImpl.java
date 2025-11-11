package com.duytoan.imajicoffee.openai.service.impl;

import com.duytoan.imajicoffee.openai.service.IWeatherDataService;
import org.springframework.stereotype.Service;

@Service
public class WeatherDataServiceImpl implements IWeatherDataService {
    @Override
    public String getWeatherData(String region) {
        // Call API
        return "Sunny, 23°C, calm winds";
    }
}
