package edu.eci.arsw.myrestaurant.model.dto;

public class OrderProduct {
    private String name;

    public OrderProduct(String name, int price, int ammount) {
        this.name = name;
        this.price = price;
        this.ammount = ammount;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getAmmount() {
        return ammount;
    }

    public void setAmmount(int ammount) {
        this.ammount = ammount;
    }

    private int price;
    private int ammount;


}
