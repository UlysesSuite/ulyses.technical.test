package com.septeo.ulyses.technical.test.dto;

import com.septeo.ulyses.technical.test.entity.Vehicle;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class VehicleSalesCount {
    private Vehicle vehicle;
    private Long salesCount;
}
