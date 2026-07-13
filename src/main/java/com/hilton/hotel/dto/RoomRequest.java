package com.hilton.hotel.dto;

import com.hilton.hotel.domain.RoomType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class RoomRequest {

    @NotBlank(message = "Room Number is request")
    @Size(max = 10, message = "Room number cannot exceed 10 characters")
    private String roomNumber;

    @NotNull(message = "Room Type is required")
    private RoomType type;

    @NotNull(message = "Price per night required" )
    @DecimalMin(value = "1.00", message = "Price must be a at least 1.00")
    @Digits(integer = 8, fraction = 2, message = "price format is invalid")
    private BigDecimal pricePerNight;

    @NotNull
    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 5, message = "Capacity cannot exceed 5")
    private Integer capacity;

    @Size(max = 1000, message = " Description cannot exceed 1000 characters")
    private String description;
}
