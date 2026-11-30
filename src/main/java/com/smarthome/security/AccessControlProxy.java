package com.smarthome.security;

public class AccessControlProxy implements DeviceControl {
    private DeviceControl realDevice;

    public AccessControlProxy(DeviceControl realDevice) {
        this.realDevice = realDevice;
    }

    private User getLoggedInUser() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) {
            System.out.println("Access denied: No user is logged in.");
        }
        return user;
    }

    @Override
    public void turnOn() {
        User user = getLoggedInUser();
        if (user == null) {
            return;
        }
        if (user.getRole() == Role.ADMIN || user.getRole() == Role.MEMBER) {
            realDevice.turnOn();
        } else {
            System.out.println("Access denied: " + user.getRole() + " cannot turn on devices.");
        }
    }

    @Override
    public void turnOff() {
        User user = getLoggedInUser();
        if (user == null) {
            return;
        }
        if (user.getRole() == Role.ADMIN || user.getRole() == Role.MEMBER) {
            realDevice.turnOff();
        } else {
            System.out.println("Access denied: " + user.getRole() + " cannot turn off devices.");
        }
    }

    @Override
    public void changeSettings(String setting) {
        User user = getLoggedInUser();
        if (user == null) {
            return;
        }
        if (user.getRole() == Role.ADMIN) {
            realDevice.changeSettings(setting);
        } else {
            System.out.println("Access denied: Only ADMIN can change device settings.");
        }
    }

    @Override
    public String getStatus() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) {
            return "Access denied: No user is logged in.";
        }
        return realDevice.getStatus();
    }
}
