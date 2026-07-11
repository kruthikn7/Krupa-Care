package com.krupacare.model;

public class RefCenter {
    private int refCenterId;
    private String name;
    private String phone;

    public RefCenter() {}

    public RefCenter(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public int getRefCenterId() { return refCenterId; }
    public void setRefCenterId(int refCenterId) { this.refCenterId = refCenterId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
