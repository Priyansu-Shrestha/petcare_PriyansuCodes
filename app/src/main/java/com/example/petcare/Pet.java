package com.example.petcare;

public class Pet {

    private int id;
    private int userId;

    private String name;
    private String breed;
    private String type;
    private String age;
    private String gender;
    private String weight;
    private String notes;
    private String photoPath;
    private String favoriteFood;
    private String allergies;

    public Pet(
            int id,
            int userId,
            String name,
            String breed,
            String type,
            String age,
            String gender,
            String weight,
            String notes,
            String photoPath,
            String favoriteFood,
            String allergies
    ) {

        this.id = id;
        this.userId = userId;
        this.name = name;
        this.breed = breed;
        this.type = type;
        this.age = age;
        this.gender = gender;
        this.weight = weight;
        this.notes = notes;
        this.photoPath = photoPath;
        this.favoriteFood = favoriteFood;
        this.allergies = allergies;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getName() { return name; }
    public String getBreed() { return breed; }
    public String getType() { return type; }
    public String getAge() { return age; }
    public String getGender() { return gender; }
    public String getWeight() { return weight; }
    public String getNotes() { return notes; }
    public String getPhotoPath() { return photoPath; }
    public String getFavoriteFood() { return favoriteFood; }
    public String getAllergies() { return allergies; }
}