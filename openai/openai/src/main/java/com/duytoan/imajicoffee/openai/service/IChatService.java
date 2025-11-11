package com.duytoan.imajicoffee.openai.service;

import java.util.Map;

public interface IChatService {
    public Map<String, Object> getTrailRecommend(String prompt);
}
