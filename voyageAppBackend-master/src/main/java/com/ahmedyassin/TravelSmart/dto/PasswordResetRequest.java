package com.ahmedyassin.TravelSmart.dto;

import com.ahmedyassin.TravelSmart.enums.PaymentMethod;
import lombok.Data;

import java.util.UUID;

@Data
public class PasswordResetRequest {
    private String email;

    public static record ReservationRequest(
            String email,
            UUID roomId,
            String checkIn,
            String checkOut,
            PaymentMethod paymentMethod
    ) {}
}

