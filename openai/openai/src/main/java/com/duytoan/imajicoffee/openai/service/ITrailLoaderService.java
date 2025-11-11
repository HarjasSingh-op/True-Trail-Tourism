package com.duytoan.imajicoffee.openai.service;

import com.duytoan.imajicoffee.openai.dto.TrailDto;

import java.util.List;

public interface ITrailLoaderService {
    List<TrailDto> getTrails();
}
