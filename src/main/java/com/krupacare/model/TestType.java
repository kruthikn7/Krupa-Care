package com.krupacare.model;

public class TestType {
    private int testId;
    private String testName;
    private String category;
    private double price;

    public TestType() {}

    public TestType(String testName, String category, double price) {
        this.testName = testName;
        this.category = category;
        this.price = price;
    }

    public int getTestId() { return testId; }
    public void setTestId(int testId) { this.testId = testId; }

    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}
