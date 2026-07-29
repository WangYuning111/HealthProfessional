package com.health.app.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonTypeName;

import java.util.Objects;

@JsonTypeInfo(
    use = JsonTypeInfo.Id.NAME,
    include = JsonTypeInfo.As.PROPERTY,
    property = "type"
)
@JsonSubTypes({
    @JsonSubTypes.Type(value = GeneralPractitioner.class, name = "general_practitioner"),
    @JsonSubTypes.Type(value = Cardiologist.class, name = "cardiologist")
})
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonTypeName("health_professional")
public abstract class HealthProfessional {

    private int id;
    private String name;
    private String department;

    protected HealthProfessional() {
        this.id = 0;
        this.name = "Unknown";
        this.department = "General";
    }

    protected HealthProfessional(int id, String name, String department) {
        this.id = id;
        this.name = name;
        this.department = department;
    }

    public abstract String getSpecialty();

    public abstract String getProfessionalSummary();

    public void printDetails() {
        System.out.println("Health Professional Details:");
        System.out.println("  ID: " + this.id);
        System.out.println("  Name: " + this.name);
        System.out.println("  Department: " + this.department);
        System.out.println("  Specialty: " + getSpecialty());
    }

    @Override
    public String toString() {
        return String.format("HealthProfessional{id=%d, name='%s', department='%s', specialty='%s'}",
                id, name, department, getSpecialty());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        HealthProfessional that = (HealthProfessional) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}
