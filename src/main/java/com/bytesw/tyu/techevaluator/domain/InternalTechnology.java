package com.bytesw.tyu.techevaluator.domain;

public final class InternalTechnology extends Technology {
    private final String teamOwner;

    private InternalTechnology(Builder builder) {
        super(
                builder.id,
                builder.name,
                builder.description,
                builder.type,
                builder.status,
                requireValue(builder.evaluationCost, "evaluationCost"));
        this.teamOwner = requireText(builder.teamOwner, "teamOwner");
    }

    public String getTeamOwner() {
        return teamOwner;
    }

    @Override
    public String getSummary() {
        return "[INTERNAL] %s | owner: %s | %s".formatted(getName(), teamOwner, getStatus());
    }

    public static final class Builder {
        private Long id;
        private String name;
        private String description;
        private TechType type;
        private TechStatus status;
        private Double evaluationCost;
        private String teamOwner;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder description(String description) {
            this.description = description;
            return this;
        }

        public Builder type(TechType type) {
            this.type = type;
            return this;
        }

        public Builder status(TechStatus status) {
            this.status = status;
            return this;
        }

        public Builder evaluationCost(double evaluationCost) {
            this.evaluationCost = evaluationCost;
            return this;
        }

        public Builder teamOwner(String teamOwner) {
            this.teamOwner = teamOwner;
            return this;
        }

        public InternalTechnology build() {
            return new InternalTechnology(this);
        }
    }
}
