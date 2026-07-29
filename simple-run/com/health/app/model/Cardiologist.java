package com.health.app.model;

import java.util.Objects;

public class Cardiologist extends HealthProfessional {

    private String boardCertificationNumber;

    public Cardiologist() {
        super();
        this.boardCertificationNumber = "Not Certified";
    }

    public Cardiologist(int id, String name, String department, String boardCertificationNumber) {
        super(id, name, department);
        this.boardCertificationNumber = boardCertificationNumber;
    }

    @Override
    public String getSpecialty() {
        return "Cardiology";
    }

    @Override
    public String getProfessionalSummary() {
        return String.format("Dr. %s is a Board-Certified Cardiologist (%s) in the %s department.",
                getName(), boardCertificationNumber, getDepartment());
    }

    @Override
    public void printDetails() {
        System.out.println("=== Cardiologist ===");
        super.printDetails();
        System.out.println("  Board Certification #: " + this.boardCertificationNumber);
        System.out.println("---------------------------");
    }

    @Override
    public String toString() {
        return String.format("Cardiologist{id=%d, name='%s', department='%s', certification='%s'}",
                getId(), getName(), getDepartment(), boardCertificationNumber);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!super.equals(o)) return false;
        Cardiologist that = (Cardiologist) o;
        return Objects.equals(boardCertificationNumber, that.boardCertificationNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), boardCertificationNumber);
    }

    public String getBoardCertificationNumber() { return boardCertificationNumber; }
    public void setBoardCertificationNumber(String boardCertificationNumber) {
        this.boardCertificationNumber = boardCertificationNumber;
    }
    @Override
    public String getExtra() { return "Board Certified: " + boardCertificationNumber; }
}
