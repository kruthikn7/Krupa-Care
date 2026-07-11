package com.krupacare.model;

public class BillItem {
    private int billItemId;
    private int billId;
    private int testId;
    private String testName;
    private String category;
    private double price;

    public BillItem() {}

    public BillItem(int testId, String testName, String category, double price) {
        this.testId = testId;
        this.testName = testName;
        this.category = category;
        this.price = price;
    }

    public int getBillItemId() { return billItemId; }
    public void setBillItemId(int billItemId) { this.billItemId = billItemId; }

    public int getBillId() { return billId; }
    public void setBillId(int billId) { this.billId = billId; }

    public int getTestId() { return testId; }
    public void setTestId(int testId) { this.testId = testId; }

    public String getTestName() { return testName; }
    public void setTestName(String testName) { this.testName = testName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}
