package com.health.app.model;

import java.util.Objects;

public class GeneralPractitioner extends HealthProfessional {

    private boolean familyDoctor;

    public GeneralPractitioner() {
        super();
        this.familyDoctor = false;
    }

    public GeneralPractitioner(int id, String name, String department, boolean familyDoctor) {
        super(id, name, department);
        this.familyDoctor = familyDoctor;
    }

    @Override
    public String getSpecialty() {
        return "General Practice";
    }

    @Override
    public String getProfessionalSummary() {
        return String.format("Dr. %s is a %sGeneral Practitioner in the %s department.",
                getName(), familyDoctor ? "Family " : "", getDepartment());
    }

    @Override
    public void printDetails() {
        System.out.println("=== General Practitioner ===");
        super.printDetails();
        System.out.println("  Family Doctor: " + (this.familyDoctor ? "Yes" : "No"));
        System.out.println("---------------------------");
    }

    @Override
    public String toString() {
        return String.format("GeneralPractitioner{id=%d, name='%s', department='%s', familyDoctor=%s}",
                getId(), getName(), getDepartment(), familyDoctor);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!super.equals(o)) return false;
        GeneralPractitioner that = (GeneralPractitioner) o;
        return familyDoctor == that.familyDoctor;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), familyDoctor);
    }

    public boolean isFamilyDoctor() { return familyDoctor; }
    public void setFamilyDoctor(boolean familyDoctor) { this.familyDoctor = familyDoctor; }
    @Override
    public String getExtra() { return familyDoctor ? "Family Doctor" : "General Practitioner"; }
}
