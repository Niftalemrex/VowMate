package com.example.vowmate;

public class ContactModel {
    private String name;
    private String number;
    private boolean isSelected;

    public ContactModel(String name, String number, boolean isSelected) {
        this.name = name;
        this.number = number;
        this.isSelected = isSelected;
    }

    public String getName() { return name; }
    public String getNumber() { return number; }
    public boolean isSelected() { return isSelected; }
    public void setSelected(boolean selected) { isSelected = selected; }
}
