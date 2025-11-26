package com.airlinereservation.model;

public class Fleet {
    private String NO_AIRCRAFT;
    private String CLUB_PRE_CAPACITY;
    private String ECO_CAPACITY;
    private String ENGINE_TYPE;
    private String CRUISE_SPEED;
    private String AIR_LENGTH;
    private String WING_SPAN;

    public Fleet() {}

    public String getNO_AIRCRAFT() { return NO_AIRCRAFT; }
    public void setNO_AIRCRAFT(String NO_AIRCRAFT) { this.NO_AIRCRAFT = NO_AIRCRAFT; }

    public String getCLUB_PRE_CAPACITY() { return CLUB_PRE_CAPACITY; }
    public void setCLUB_PRE_CAPACITY(String CLUB_PRE_CAPACITY) { this.CLUB_PRE_CAPACITY = CLUB_PRE_CAPACITY; }

    public String getECO_CAPACITY() { return ECO_CAPACITY; }
    public void setECO_CAPACITY(String ECO_CAPACITY) { this.ECO_CAPACITY = ECO_CAPACITY; }

    public String getENGINE_TYPE() { return ENGINE_TYPE; }
    public void setENGINE_TYPE(String ENGINE_TYPE) { this.ENGINE_TYPE = ENGINE_TYPE; }

    public String getCRUISE_SPEED() { return CRUISE_SPEED; }
    public void setCRUISE_SPEED(String CRUISE_SPEED) { this.CRUISE_SPEED = CRUISE_SPEED; }

    public String getAIR_LENGTH() { return AIR_LENGTH; }
    public void setAIR_LENGTH(String AIR_LENGTH) { this.AIR_LENGTH = AIR_LENGTH; }

    public String getWING_SPAN() { return WING_SPAN; }
    public void setWING_SPAN(String WING_SPAN) { this.WING_SPAN = WING_SPAN; }

    @Override
    public String toString() {
        return "Fleet{" +
                "NO_AIRCRAFT='" + NO_AIRCRAFT + '\'' +
                ", CLUB_PRE_CAPACITY='" + CLUB_PRE_CAPACITY + '\'' +
                ", ECO_CAPACITY='" + ECO_CAPACITY + '\'' +
                ", ENGINE_TYPE='" + ENGINE_TYPE + '\'' +
                ", CRUISE_SPEED='" + CRUISE_SPEED + '\'' +
                ", AIR_LENGTH='" + AIR_LENGTH + '\'' +
                ", WING_SPAN='" + WING_SPAN + '\'' +
                '}';
    }
}