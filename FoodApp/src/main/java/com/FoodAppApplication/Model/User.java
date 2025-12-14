package com.FoodAppApplication.Model;

public class User {
    private Long id;
    private String username;
    private String passwordHash;
    private String role;
    private String currentJti;

    // getters and setters
    public Long getId(){return id;}
    public void setId(Long id){this.id=id;}

    public String getUsername(){return username;}
    public void setUsername(String u){this.username=u;}

    public String getPassword_hash(){return passwordHash;}
    public void setPassword_hash(String p){this.passwordHash=p;}

    public String getRole(){return role;}
    public void setRole(String r){this.role=r;}

    public String getCurrentJti(){return currentJti;}
    public void setCurrentJti(String j){this.currentJti=j;}
}
