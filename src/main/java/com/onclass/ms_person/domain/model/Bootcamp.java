package com.onclass.ms_person.domain.model;

import java.time.LocalDate;

public class Bootcamp {
    private Long id;
    private String name;
    private LocalDate launchDate;
    private Integer duration;

    public Bootcamp() {}

    public Bootcamp(Long id, String name, LocalDate launchDate, Integer duration) {
        this.id = id;
        this.name = name;
        this.launchDate = launchDate;
        this.duration = duration;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getDuration() {
        return duration;
    }

    public void setDuration(Integer duration) {
        this.duration = duration;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LocalDate getLaunchDate() {
        return launchDate;
    }

    public void setLaunchDate(LocalDate launchDate) {
        this.launchDate = launchDate;
    }

    public LocalDate getEndDate() {
        return launchDate.plusDays(duration);
    }
}
