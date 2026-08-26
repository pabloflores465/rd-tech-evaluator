package com.bytesw.tyu.techevaluator.domain;

import com.bytesw.tyu.techevaluator.exception.CustomException;

public abstract class Technology implements Evaluable {
    private final Long id;
    private final String name;
    private final String description;
    private final TechType type;
    private TechStatus status;
    private final double evaluationCost;

    protected Technology(
            Long id,
            String name,
            String description,
            TechType type,
            TechStatus status,
            double evaluationCost) {
        this.id = requireValue(id, "id");
        this.name = requireText(name, "name");
        this.description = description == null ? "" : description.trim();
        this.type = requireValue(type, "type");
        this.status = requireValue(status, "status");

        if (evaluationCost < 0) {
            throw new CustomException("Evaluation cost cannot be negative");
        }
        this.evaluationCost = evaluationCost;
    }

    protected static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new CustomException("The " + fieldName + " field is required");
        }
        return value.trim();
    }

    protected static <T> T requireValue(T value, String fieldName) {
        if (value == null) {
            throw new CustomException("The " + fieldName + " field is required");
        }
        return value;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public TechType getType() {
        return type;
    }

    @Override
    public TechStatus getStatus() {
        return status;
    }

    public void setStatus(TechStatus status) {
        this.status = requireValue(status, "status");
    }

    public double getEvaluationCost() {
        return evaluationCost;
    }

    @Override
    public abstract String getSummary();

    @Override
    public boolean isProductionReady() {
        return status == TechStatus.ADOPTED;
    }

    @Override
    public String toString() {
        return "Technology{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", type=" + type +
                ", status=" + status +
                ", evaluationCost=" + evaluationCost +
                '}';
    }
}
