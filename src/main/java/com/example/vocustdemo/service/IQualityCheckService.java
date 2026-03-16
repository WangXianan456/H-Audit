package com.example.vocustdemo.service;

import com.example.vocustdemo.entity.ServiceSession;

public interface IQualityCheckService {
    /**
     * Execute quality check for a specific session
     * @param sessionId The ID of the session to check
     */
    void executeQualityCheck(Long sessionId);

    /**
     * Execute quality check for a specific session by entity
     */
    void executeQualityCheck(ServiceSession session);
}

