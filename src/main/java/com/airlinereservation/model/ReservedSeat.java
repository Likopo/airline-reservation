package com.airlinereservation.model;

public class ReservedSeat {
    private String F_CODE;
    private int T_RES_ECO_SEAT;
    private int T_RES_EXE_SEAT;
    private String T_DATE;
    private int WAITING_NO;

    public ReservedSeat() {}

    public String getF_CODE() { return F_CODE; }
    public void setF_CODE(String F_CODE) { this.F_CODE = F_CODE; }

    public int getT_RES_ECO_SEAT() { return T_RES_ECO_SEAT; }
    public void setT_RES_ECO_SEAT(int T_RES_ECO_SEAT) { this.T_RES_ECO_SEAT = T_RES_ECO_SEAT; }

    public int getT_RES_EXE_SEAT() { return T_RES_EXE_SEAT; }
    public void setT_RES_EXE_SEAT(int T_RES_EXE_SEAT) { this.T_RES_EXE_SEAT = T_RES_EXE_SEAT; }

    public String getT_DATE() { return T_DATE; }
    public void setT_DATE(String T_DATE) { this.T_DATE = T_DATE; }

    public int getWAITING_NO() { return WAITING_NO; }
    public void setWAITING_NO(int WAITING_NO) { this.WAITING_NO = WAITING_NO; }

    @Override
    public String toString() {
        return "ReservedSeat{" +
                "F_CODE='" + F_CODE + '\'' +
                ", T_RES_ECO_SEAT=" + T_RES_ECO_SEAT +
                ", T_RES_EXE_SEAT=" + T_RES_EXE_SEAT +
                ", T_DATE='" + T_DATE + '\'' +
                ", WAITING_NO=" + WAITING_NO +
                '}';
    }
}