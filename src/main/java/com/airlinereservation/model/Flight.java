// Flight.java - FIXED (F_CODE as integer)
package com.airlinereservation.model;

public class Flight {
    private int F_CODE;  // Changed from String to int
    private String F_NAME;
    private String C_CODE;
    private int T_ECO_SEAT_NO;
    private int T_EXE_SEAT_NO;

    // Getters and Setters - using consistent naming convention
    public int getF_CODE() { return F_CODE; }  // Changed return type to int
    public void setF_CODE(int F_CODE) { this.F_CODE = F_CODE; }  // Changed parameter type to int

    public String getF_NAME() { return F_NAME; }
    public void setF_NAME(String F_NAME) { this.F_NAME = F_NAME; }

    public String getC_CODE() { return C_CODE; }
    public void setC_CODE(String C_CODE) { this.C_CODE = C_CODE; }

    public int getT_ECO_SEAT_NO() { return T_ECO_SEAT_NO; }
    public void setT_ECO_SEAT_NO(int T_ECO_SEAT_NO) { this.T_ECO_SEAT_NO = T_ECO_SEAT_NO; }

    public int getT_EXE_SEAT_NO() { return T_EXE_SEAT_NO; }
    public void setT_EXE_SEAT_NO(int T_EXE_SEAT_NO) { this.T_EXE_SEAT_NO = T_EXE_SEAT_NO; }

    @Override
    public String toString() {
        return "Flight{" +
                "F_CODE=" + F_CODE +  // Changed from ' to =
                ", F_NAME='" + F_NAME + '\'' +
                ", C_CODE='" + C_CODE + '\'' +
                ", T_ECO_SEAT_NO=" + T_ECO_SEAT_NO +
                ", T_EXE_SEAT_NO=" + T_EXE_SEAT_NO +
                '}';
    }
}