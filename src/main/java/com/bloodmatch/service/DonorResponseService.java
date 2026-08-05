package com.bloodmatch.service;

import com.bloodmatch.entity.ResponseStatus;

public interface DonorResponseService {
    void respondToEmergency(String donorEmail, Long emergencyId, ResponseStatus status, Integer unitsDonated);
    void respondToEmergency(Long donorId, Long emergencyId, ResponseStatus status, Integer unitsDonated);
}
