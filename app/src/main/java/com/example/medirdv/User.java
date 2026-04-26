package com.example.medirdv;

public class User {
    public final long id;
    public final String nom;
    public final String email;
    public final String role;

    public User(long id, String nom, String email, String role) {
        this.id = id;
        this.nom = nom;
        this.email = email;
        this.role = role;
    }
}
