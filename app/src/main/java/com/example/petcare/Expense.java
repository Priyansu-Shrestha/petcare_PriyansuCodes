package com.example.petcare;

public class Expense {

    private int id;
    private int userId;
    private int petId;

    private String title;
    private double amount;
    private String category;
    private String date;
    private String notes;

    public Expense(int id, int userId, int petId, String title, double amount,
                   String category, String date, String notes) {

        this.id = id;
        this.userId = userId;
        this.petId = petId;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.date = date;
        this.notes = notes;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getPetId() { return petId; }
    public String getTitle() { return title; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getDate() { return date; }
    public String getNotes() { return notes; }

    public void setPetId(int petId) { this.petId = petId; }
    public void setTitle(String title) { this.title = title; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setCategory(String category) { this.category = category; }
    public void setDate(String date) { this.date = date; }
    public void setNotes(String notes) { this.notes = notes; }
}