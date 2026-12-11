package com.smarthome.devices.vendor_apis;

/**
 * Simulated third-party SDK for Vendor A smart lights.
 * Notice its method names and units (power bit 1/0, lumens 0..1000)
 * do not match our application's Device/Light interface.
 */
public class VendorALightAPI {
    private final String serialId;
    private final String label;
    private int powerBit;       // 1 = ON, 0 = OFF
    private int lumens;         // 0 to 1000 lumens
    private boolean linkAlive;
    private String errorCode;   // "NONE" when healthy

    public VendorALightAPI(String serialId, String label) {
        this.serialId = serialId;
        this.label = label;
        this.powerBit = 0;
        this.lumens = 800;
        this.linkAlive = true;
        this.errorCode = "NONE";
    }

    public String getSerialId() {
        return serialId;
    }

    public String getLabel() {
        return label;
    }

    public void switchPower(int bit) {
        this.powerBit = (bit == 1) ? 1 : 0;
        System.out.println("[VendorA Light API] " + label + " powerBit set to " + this.powerBit);
    }

    public int getPowerBit() {
        return powerBit;
    }

    public void setLumens(int lumens) {
        this.lumens = Math.max(0, Math.min(1000, lumens));
        System.out.println("[VendorA Light API] " + label + " lumens set to " + this.lumens);
    }

    public int getLumens() {
        return lumens;
    }

    public boolean isLinkAlive() {
        return linkAlive;
    }

    public void setLinkAlive(boolean linkAlive) {
        this.linkAlive = linkAlive;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = (errorCode == null || errorCode.isBlank()) ? "NONE" : errorCode;
    }
}
