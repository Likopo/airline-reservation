// Cancellation.java - FIXED (revert DAYS_LEFT to integer)
package com.airlinereservation.model;

public class Cancellation {
    private String CUST_CODE;
    private String CLASS;
    private int S_NO;               // Seat Number
    private int DAYS_LEFT;          // Changed back to int
    private int HOURS_LEFT;
    private double BASIC_AMOUNT;    // Fixed typo
    private double CANCEL_AMOU_NT;

    public Cancellation() {}

    public String getCUST_CODE() { return CUST_CODE; }
    public void setCUST_CODE(String CUST_CODE) { this.CUST_CODE = CUST_CODE; }

    public String getCLASS() { return CLASS; }
    public void setCLASS(String CLASS) { this.CLASS = CLASS; }

    public int getS_NO() { return S_NO; }
    public void setS_NO(int S_NO) { this.S_NO = S_NO; }

    public int getDAYS_LEFT() { return DAYS_LEFT; }  // Back to int
    public void setDAYS_LEFT(int DAYS_LEFT) { this.DAYS_LEFT = DAYS_LEFT; }  // Back to int

    public int getHOURS_LEFT() { return HOURS_LEFT; }
    public void setHOURS_LEFT(int HOURS_LEFT) { this.HOURS_LEFT = HOURS_LEFT; }

    public double getBASIC_AMOUNT() { return BASIC_AMOUNT; }
    public void setBASIC_AMOUNT(double BASIC_AMOUNT) { this.BASIC_AMOUNT = BASIC_AMOUNT; }

    public double getCANCEL_AMOUNT() { return CANCEL_AMOU_NT; }
    public void setCANCEL_AMOUNT(double CANCEL_AMOUNT) { this.CANCEL_AMOU_NT = CANCEL_AMOUNT; }

    @Override
    public String toString() {
        return "Cancellation{" +
                "CUST_CODE='" + CUST_CODE + '\'' +
                ", CLASS='" + CLASS + '\'' +
                ", S_NO=" + S_NO +
                ", DAYS_LEFT=" + DAYS_LEFT +
                ", HOURS_LEFT=" + HOURS_LEFT +
                ", BASIC_AMOUNT=" + BASIC_AMOUNT +
                ", CANCEL_AMOUNT=" + CANCEL_AMOU_NT +
                '}';
    }

    // Helper methods
    public double getRefundAmount() {
        return BASIC_AMOUNT - CANCEL_AMOU_NT;
    }

    public boolean isRefundable() {
        return DAYS_LEFT > 0 && getRefundAmount() > 0;
    }

    public String getStatus() {
        if (DAYS_LEFT <= 0) {
            return "Travel Date Passed";
        } else if (isRefundable()) {
            return "Refundable";
        } else {
            return "Non-Refundable";
        }
    }
}