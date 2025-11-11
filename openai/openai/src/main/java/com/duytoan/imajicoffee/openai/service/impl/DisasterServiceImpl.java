package com.duytoan.imajicoffee.openai.service.impl;

import com.duytoan.imajicoffee.openai.service.IDisasterService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class DisasterServiceImpl implements IDisasterService {


    private final WebClient webClient = WebClient.create("https://eonet.gsfc.nasa.gov/api/v3");


    @Override
    public String getRecentDisasters(String category) {
        return "";
    }
}
