// ReservationResult.java - NEW FILE
package com.airlinereservation.model;

public class ReservationResult {
    private boolean success;
    private boolean waitingList;
    private int waitingNumber;
    private String seatNumber;
    private String pnr;

    public ReservationResult(boolean success, boolean waitingList, int waitingNumber,
                             String seatNumber, String pnr) {
        this.success = success;
        this.waitingList = waitingList;
        this.waitingNumber = waitingNumber;
        this.seatNumber = seatNumber;
        this.pnr = pnr;
    }

    // Getters
    public boolean isSuccess() { return success; }
    public boolean isWaitingList() { return waitingList; }
    public int getWaitingNumber() { return waitingNumber; }
    public String getSeatNumber() { return seatNumber; }
    public String getPnr() { return pnr; }
}