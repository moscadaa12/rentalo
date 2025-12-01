package com.example.rentaloapp;

// Dentro de Room.java

public class Room {
    public long id;
    public long propertyId;
    public String nameNumber;
    public double rentPrice;
    public String status;      // <--- NUEVO
    public long tenantId;      // <--- NUEVO

    public int paymentDay;
}