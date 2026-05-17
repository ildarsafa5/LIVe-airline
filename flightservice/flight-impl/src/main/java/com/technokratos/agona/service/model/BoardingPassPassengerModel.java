package com.technokratos.agona.service.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BoardingPassPassengerModel {
    private String firstName;
    private String lastName;
    private String middleName;
    private String passport;
    private String flightNumber;
    private String seatNumber;
    private String seatClass;
    private String departureCode;
    private String departureCity;
    private String departureTime;
    private String departureDate;
    private String arrivalCode;
    private String arrivalCity;
    private String arrivalTime;
    private String arrivalDate;
}