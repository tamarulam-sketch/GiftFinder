package com.example.myprojectb;
public class GiftShop {
    private String name;
    private String address;
    private String price;
    private String websiteUrl;
    public GiftShop(String name, String address, String price, String websiteUrl) {
        this.name = name;
        this.address = address;
        this.price = price;
        this.websiteUrl = websiteUrl;
    }
    public String getName() {
        return name;
    }
    public String getAddress() {
        return address;
    }
    public String getPrice() {
        return price;
    }
    public String getWebsiteUrl() {
        return websiteUrl;
    }
}