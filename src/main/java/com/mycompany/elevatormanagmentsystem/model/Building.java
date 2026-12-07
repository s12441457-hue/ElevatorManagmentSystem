package com.mycompany.elevatormanagmentsystem.model;

public class Building {
    
    private int buildingId;
    private String buildingName;
    private String city;
    private String street;
    private int floorsCount;
    private String contactPerson;
    private int clientId;
    
    
    

    public Building() {
    }

    public Building(int buildingId, String buildingName, String city, String street,
                    int floorsCount, String contactPerson, int clientId) {
        this.buildingId = buildingId;
        this.buildingName = buildingName;
        this.city = city;
        this.street = street;
        this.floorsCount = floorsCount;
        this.contactPerson = contactPerson;
        this.clientId = clientId;
    }

    public int getBuildingId() { return buildingId; }
    public void setBuildingId(int buildingId) { this.buildingId = buildingId; }

    public String getBuildingName() { return buildingName; }
    public void setBuildingName(String buildingName) { this.buildingName = buildingName; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    public int getFloorsCount() { return floorsCount; }
    public void setFloorsCount(int floorsCount) { this.floorsCount = floorsCount; }

    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
}
