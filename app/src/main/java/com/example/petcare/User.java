package com.example.petcare;

public class User {

    private int id;
    private String name;
    private String email;
    private String password;
    private String phone;
    private String photoPath;

    // =========================================================
    // EMPTY CONSTRUCTOR
    // =========================================================

    public User() {
    }

    // =========================================================
    // FULL CONSTRUCTOR
    // =========================================================

    public User(
            int id,
            String name,
            String email,
            String password,
            String phone,
            String photoPath
    ) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.photoPath = photoPath;
    }

    // =========================================================
    // GETTERS
    // =========================================================

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getPhone() {
        return phone;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    // =========================================================
    // SETTERS
    // =========================================================

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }
}

