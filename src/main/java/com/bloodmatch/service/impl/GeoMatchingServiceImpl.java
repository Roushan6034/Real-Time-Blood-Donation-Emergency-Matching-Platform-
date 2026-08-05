package com.bloodmatch.service.impl;

import com.bloodmatch.dto.response.NearbyDonorResponse;
import com.bloodmatch.entity.BloodGroup;
import com.bloodmatch.entity.Donor;
import com.bloodmatch.repository.DonorRepository;
import com.bloodmatch.service.GeoMatchingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GeoMatchingServiceImpl implements GeoMatchingService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final DonorRepository donorRepository;

    private static final String GEO_KEY_PREFIX = "donors:geo:";

    @Override
    public void updateDonorLocation(Long donorId, String bloodGroup, double latitude, double longitude) {
        String key = GEO_KEY_PREFIX + bloodGroup;
        // Using redisTemplate to add point to GEO index
        redisTemplate.opsForGeo().add(key, new Point(longitude, latitude), String.valueOf(donorId));
    }

    @Override
    public void removeDonorLocation(Long donorId, String bloodGroup) {
        String key = GEO_KEY_PREFIX + bloodGroup;
        redisTemplate.opsForGeo().remove(key, String.valueOf(donorId));
    }

    @Override
    public List<NearbyDonorResponse> findNearbyDonors(BloodGroup bloodGroup, double latitude, double longitude, double radiusInKm) {
        String key = GEO_KEY_PREFIX + bloodGroup.name();
        
        Circle circle = new Circle(new Point(longitude, latitude), new Distance(radiusInKm, Metrics.KILOMETERS));
        
        RedisGeoCommands.GeoRadiusCommandArgs args = RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs()
                .includeDistance()
                .sortAscending();

        GeoResults<RedisGeoCommands.GeoLocation<Object>> results = redisTemplate.opsForGeo().radius(key, circle, args);

        List<NearbyDonorResponse> nearbyDonors = new ArrayList<>();
        
        if (results != null) {
            results.forEach(result -> {
                Long donorId = Long.parseLong((String) result.getContent().getName());
                double distance = result.getDistance().getValue();
                
                // Fetch donor details from MySQL
                Optional<Donor> donorOpt = donorRepository.findById(donorId);
                
                donorOpt.ifPresent(donor -> {
                    if (donor.isAvailable()) { // Only return if they are available
                        nearbyDonors.add(NearbyDonorResponse.builder()
                                .donorId(donor.getId())
                                .fullName(donor.getFullName())
                                .donorEmail(donor.getUser().getEmail())
                                .bloodGroup(donor.getBloodGroup().name())
                                .phoneNumber(donor.getPhoneNumber())
                                .distanceKm(Math.round(distance * 100.0) / 100.0)
                                .build());
                    }
                });
            });
        }
        
        return nearbyDonors;
    }
}
