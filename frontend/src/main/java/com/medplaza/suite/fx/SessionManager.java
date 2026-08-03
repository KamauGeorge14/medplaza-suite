package com.medplaza.suite.fx;

public class SessionManager {

    private static SessionManager instance;

    private String token;
    private String userEmail;
    private String userName;
    private String userRole;
    private Long   doctorId;   // non-null when role == DOCTOR

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) instance = new SessionManager();
        return instance;
    }

    // ── Getters ─────────────────────────────────────────────────────────────

    public String getToken()     { return token; }
    public String getUserEmail() { return userEmail; }
    public String getUserName()  { return userName; }
    public String getUserRole()  { return userRole; }
    public Long   getDoctorId()  { return doctorId; }

    public boolean isAdmin()       { return "ADMIN".equalsIgnoreCase(userRole); }
    public boolean isDoctor()      { return "DOCTOR".equalsIgnoreCase(userRole); }
    public boolean isReceptionist(){ return "RECEPTIONIST".equalsIgnoreCase(userRole); }

    // ── Setters ─────────────────────────────────────────────────────────────

    public void setToken(String token)         { this.token     = token; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }
    public void setUserName(String userName)   { this.userName  = userName; }
    public void setUserRole(String userRole)   { this.userRole  = userRole; }
    public void setDoctorId(Long doctorId)     { this.doctorId  = doctorId; }

    public void clearSession() {
        token     = null;
        userEmail = null;
        userName  = null;
        userRole  = null;
        doctorId  = null;
    }

    public boolean isLoggedIn() {
        return token != null && !token.isEmpty();
    }
}
