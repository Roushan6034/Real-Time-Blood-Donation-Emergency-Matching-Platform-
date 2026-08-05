package com.bloodmatch.config;

import com.bloodmatch.entity.Donor;
import com.bloodmatch.repository.DonorRepository;
import com.bloodmatch.service.GeoMatchingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class RedisDataHydrator {

    private final DonorRepository donorRepository;
    private final GeoMatchingService geoMatchingService;

    @EventListener(ApplicationReadyEvent.class)
    public void hydrateRedisFromMySQL() {
        log.info("Starting Redis Data Hydration...");
        
        List<Donor> allDonors = donorRepository.findAll();
        int hydratedCount = 0;
        
        for (Donor donor : allDonors) {
            if (donor.getLatitude() != null && donor.getLongitude() != null && donor.getBloodGroup() != null) {
                geoMatchingService.updateDonorLocation(
                        donor.getId(),
                        donor.getBloodGroup().name(),
                        donor.getLatitude(),
                        donor.getLongitude()
                );
                hydratedCount++;
            }
        }
        
        log.info("Successfully hydrated {} donors into Redis Geo-Index!", hydratedCount);
    }
}
