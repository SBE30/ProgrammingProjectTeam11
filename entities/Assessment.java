package entities;

import enums.AssessmentType;

import java.time.LocalDate;

public class Assessment {
    private String title;
    private double weight;
    private LocalDate deadline;
    private AssessmentType type;

    public Assessment(String title, double weight, LocalDate deadline, AssessmentType type) {
        this.title = title;
        this.weight = weight;
        this.deadline = deadline;
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public AssessmentType getType() {
        return type;
    }

    public void setType(AssessmentType type) {
        this.type = type;
    }
}