package com.bloodmatch.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardNotification {
    private Long emergencyId;
    private String donorName;
    private String donorPhone;
    private String status;
    private Integer unitsFulfilled;
    private Integer unitsNeeded;
    private Integer unitsDonated;
}
