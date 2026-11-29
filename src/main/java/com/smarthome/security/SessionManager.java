package com.smarthome.security;

public class SessionManager {
    private static SessionManager instance = null;

    private User currentUser;
    private Household currentHousehold;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void setCurrentHousehold(Household household) {
        this.currentHousehold = household;
    }

    public Household getCurrentHousehold() {
        return currentHousehold;
    }

    public void login(User user) {
        this.currentUser = user;
    }

    public boolean login(String username, String password) {
        if (currentHousehold == null) {
            return false;
        }
        User user = currentHousehold.findUser(username);
        if (user != null && password != null && password.equals(user.getPassword())) {
            this.currentUser = user;
            return true;
        }
        return false;
    }

    public void logout() {
        this.currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}
