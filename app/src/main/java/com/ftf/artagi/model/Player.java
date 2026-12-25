package com.ftf.artagi.model;

public class Player {

    private long id;
    private String name;
    private String position;
    private int shirtNumber;
    private String photoUri;

    public Player(long id, String name, String position,
                  int shirtNumber, String photoUri) {
        this.id = id;
        this.name = name;
        this.position = position;
        this.shirtNumber = shirtNumber;
        this.photoUri = photoUri;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPosition() {
        return position;
    }

    public int getShirtNumber() {
        return shirtNumber;
    }

    public String getPhotoUri() {
        return photoUri;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public void setShirtNumber(int shirtNumber) {
        this.shirtNumber = shirtNumber;
    }

    @Override
    public String toString() {
        return shirtNumber + " - " + name + " (" + position + ")";
    }
}