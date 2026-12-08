package com.example.ot_10;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class Enrollment {
    private SimpleIntegerProperty id= new SimpleIntegerProperty();
    private SimpleStringProperty name= new SimpleStringProperty();
    private SimpleStringProperty surname= new SimpleStringProperty();
    private Course course;
    private SimpleStringProperty date= new SimpleStringProperty();

    public Enrollment(int id,String name, String surname,Course course,String date){
        this.id.set(id);
        this.name.set(name);
        this.surname.set(surname);
        this.course=course;
        this.date.set(date);
    }

    public int getId() {
        return id.get();
    }

    public SimpleIntegerProperty idProperty() {
        return id;
    }

    public void setId(int id) {
        this.id.set(id);
    }

    public String getName() {
        return name.get();
    }

    public SimpleStringProperty nameProperty() {
        return name;
    }

    public void setName(String name) {
        this.name.set(name);
    }

    public String getSurname() {
        return surname.get();
    }

    public SimpleStringProperty surnameProperty() {
        return surname;
    }

    public void setSurname(String surname) {
        this.surname.set(surname);
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public String getDate() {
        return date.get();
    }

    public SimpleStringProperty dateProperty() {
        return date;
    }

    public void setDate(String date) {
        this.date.set(date);
    }
}
