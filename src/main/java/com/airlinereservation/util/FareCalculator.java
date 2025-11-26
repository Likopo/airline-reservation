package com.airlinereservation.util;

public class FareCalculator {
    public static double applyConcession(double baseFare, String concessionType) {
        switch (concessionType) {
            case "Student": return baseFare * 0.75;      // 25% off
            case "Senior Citizen": return baseFare * 0.60; // 40% off
            case "Cancer Patient": return baseFare * 0.50; // 50% off
            default: return baseFare;
        }
    }
}