package com.projects.sms;

import java.util.Objects;

public class Student {
    private long id;
    private String name;
    private String rollNumber;
    private String grade;
    private String email;
    private String phone;

    public Student(long id, String name, String rollNumber, String grade, String email, String phone) {
        this.id = id;
        this.name = name;
        this.rollNumber = rollNumber;
        this.grade = grade;
        this.email = email;
        this.phone = phone;
    }

    public long getId() { return id; }
    public String getName() { return name; }
    public String getRollNumber() { return rollNumber; }
    public String getGrade() { return grade; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    public void setName(String name) { this.name = name; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
    public void setGrade(String grade) { this.grade = grade; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }

    @Override public String toString() {
        return "Student{id=" + id + ", name='" + name + "', roll='" + rollNumber + "', grade='" + grade +
                "', email='" + email + "', phone='" + phone + "'}";
    }

    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student)) return false;
        Student s = (Student) o;
        return id == s.id;
    }

    @Override public int hashCode() {
        return Objects.hash(id);
    }
}
