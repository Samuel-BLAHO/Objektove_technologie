package com.example.ot_databazebs;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class Expense {
    private SimpleIntegerProperty id=new SimpleIntegerProperty();
    private SimpleIntegerProperty price= new SimpleIntegerProperty();
    private SimpleStringProperty date=new SimpleStringProperty();
    private Shop shop;
    private Category category;

    public Expense(int id, int price, String date,Shop shop,Category category){
        this.id.set(id);
        this.price.set(price);
        this.date.set(date);
        this.category=category;
        this.shop=shop;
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

    public int getPrice() {
        return price.get();
    }

    public SimpleIntegerProperty priceProperty() {
        return price;
    }

    public void setPrice(int price) {
        this.price.set(price);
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

    public Shop getShop() {
        return shop;
    }

    public void setShop(Shop shop) {
        this.shop = shop;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
}
