// Customer.java - UPDATED
package com.airlinereservation.model;

import java.time.LocalDate;

public class Customer {
    private String tDate;              // Travel Date
    private String custName;
    private String fatherName;
    private String gender;
    private LocalDate dob;
    private String address;
    private String telNo;
    private String profession;
    private String security;
    private String concession;

    public Customer() {}

    // Getters and Setters
    public String getTDate() { return tDate; }
    public void setTDate(String tDate) { this.tDate = tDate; }

    public String getCustName() { return custName; }
    public void setCustName(String custName) { this.custName = custName; }

    public String getFatherName() { return fatherName; }
    public void setFatherName(String fatherName) { this.fatherName = fatherName; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getTelNo() { return telNo; }
    public void setTelNo(String telNo) { this.telNo = telNo; }

    public String getProfession() { return profession; }
    public void setProfession(String profession) { this.profession = profession; }

    public String getSecurity() { return security; }
    public void setSecurity(String security) { this.security = security; }

    public String getConcession() { return concession; }
    public void setConcession(String concession) { this.concession = concession; }

    @Override
    public String toString() {
        return "Customer{" +
                "tDate='" + tDate + '\'' +
                ", custName='" + custName + '\'' +
                ", fatherName='" + fatherName + '\'' +
                ", gender='" + gender + '\'' +
                ", dob=" + dob +
                ", address='" + address + '\'' +
                ", telNo='" + telNo + '\'' +
                ", profession='" + profession + '\'' +
                ", security='" + security + '\'' +
                ", concession='" + concession + '\'' +
                '}';
    }

    // Helper methods
    public int getAge() {
        if (dob == null) return 0;
        return java.time.Period.between(dob, java.time.LocalDate.now()).getYears();
    }

    public boolean isEligibleForConcession() {
        return !"None".equals(concession);
    }

    public String getDisplayInfo() {
        return custName + " | " + telNo + " | " + profession + " | " + concession + " Concession";
    }
}