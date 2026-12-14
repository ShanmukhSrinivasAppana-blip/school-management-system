package com.school.model;

/**
 * Model representing a Subject taught in a class.
 */
public class Subject {
    private Long id;
    private String name;
    private String className;

    public Subject() {}

    public Subject(Long id, String name, String className) {
        this.id = id;
        this.name = name;
        this.className = className;
    }

    public Subject(String name, String className) {
        this.name = name;
        this.className = className;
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

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    @Override
    public String toString() {
        return name;
    }
}
