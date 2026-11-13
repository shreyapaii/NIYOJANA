package com.niyojana.engine.datamgmt.embedded;

import jakarta.validation.constraints.Pattern;

/**
 * Operating hours boundaries for institutional operations and transit reference
 */
public class OperatingHours {

    @Pattern(regexp = "^(?:[01]\\d|2[0-3]):[0-5]\\d$", message = "openTime must follow HH:mm format")
    private String openTime;

    @Pattern(regexp = "^(?:[01]\\d|2[0-3]):[0-5]\\d$", message = "closeTime must follow HH:mm format")
    private String closeTime;

    public OperatingHours() {
    }

    public OperatingHours(String openTime, String closeTime) {
        this.openTime = openTime;
        this.closeTime = closeTime;
    }

    public String getOpenTime() {
        return openTime;
    }

    public void setOpenTime(String openTime) {
        this.openTime = openTime;
    }

    public String getCloseTime() {
        return closeTime;
    }

    public void setCloseTime(String closeTime) {
        this.closeTime = closeTime;
    }
}
