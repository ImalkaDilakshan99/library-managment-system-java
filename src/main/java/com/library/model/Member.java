
package com.library.model;

import java.time.LocalDate;

public class Member {

    private String memberId;
    private String name;
    private String email;
    private String phone;
    private String address;
    private LocalDate registeredDate;

    public Member(
            String memberId,
            String name,
            String email,
            String phone,
            String address,
            LocalDate registeredDate) {

        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.registeredDate = registeredDate;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public LocalDate getRegisteredDate() {
        return registeredDate;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
