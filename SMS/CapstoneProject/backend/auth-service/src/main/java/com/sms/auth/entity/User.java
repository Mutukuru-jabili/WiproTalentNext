package com.sms.auth.entity;
import jakarta.persistence.*;
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    public String name;
    @Column(unique = true, nullable = false)
    public String email;
    public String password;
    public String role;
    public User() {}
    public User(String n, String e, String p, String r) {
        name = n;
        email = e;
        password = p;
        role = r;
    }
}
