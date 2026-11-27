package com.onclass.ms_person.domain.model;

import java.util.List;

public class Person {
    private Long id;
    private String name;
    private String email;
    private Integer age;

    public Person() {}

    public Person(Long id, String name, String email, Integer age, List<Long> bootcampIds) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.age = age;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }
}
