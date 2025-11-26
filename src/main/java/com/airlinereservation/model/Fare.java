package com.airlinereservation.model;

import java.time.LocalTime;

public class Fare {
    private String ROUTE_CODE;
    private String S_PLACE;
    private String VIA;
    private String D_PLACE;
    private LocalTime D_TIME;   // Departure time
    private LocalTime A_TIME;   // Arrival time
    private String F_CODE;
    private String C_CODE;
    private double FARE;        // stored as TEXT in spec, but logically numeric

    public Fare() {}

    public String getROUTE_CODE() { return ROUTE_CODE; }
    public void setROUTE_CODE(String ROUTE_CODE) { this.ROUTE_CODE = ROUTE_CODE; }

    public String getS_PLACE() { return S_PLACE; }
    public void setS_PLACE(String S_PLACE) { this.S_PLACE = S_PLACE; }

    public String getVIA() { return VIA; }
    public void setVIA(String VIA) { this.VIA = VIA; }

    public String getD_PLACE() { return D_PLACE; }
    public void setD_PLACE(String D_PLACE) { this.D_PLACE = D_PLACE; }

    public LocalTime getD_TIME() { return D_TIME; }
    public void setD_TIME(LocalTime D_TIME) { this.D_TIME = D_TIME; }

    public LocalTime getA_TIME() { return A_TIME; }
    public void setA_TIME(LocalTime A_TIME) { this.A_TIME = A_TIME; }

    public String getF_CODE() { return F_CODE; }
    public void setF_CODE(String F_CODE) { this.F_CODE = F_CODE; }

    public String getC_CODE() { return C_CODE; }
    public void setC_CODE(String C_CODE) { this.C_CODE = C_CODE; }

    public double getFARE() { return FARE; }
    public void setFARE(double FARE) { this.FARE = FARE; }

    @Override
    public String toString() {
        return "Fare{" +
                "ROUTE_CODE='" + ROUTE_CODE + '\'' +
                ", S_PLACE='" + S_PLACE + '\'' +
                ", VIA='" + VIA + '\'' +
                ", D_PLACE='" + D_PLACE + '\'' +
                ", D_TIME=" + D_TIME +
                ", A_TIME=" + A_TIME +
                ", F_CODE='" + F_CODE + '\'' +
                ", C_CODE='" + C_CODE + '\'' +
                ", FARE=" + FARE +
                '}';
    }
}