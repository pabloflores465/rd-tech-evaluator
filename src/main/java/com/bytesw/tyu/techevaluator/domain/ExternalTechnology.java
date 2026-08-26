package com.bytesw.tyu.techevaluator.domain;

public final class ExternalTechnology extends Technology {
    private final String vendor;
    private final String licenseType;

    private ExternalTechnology(Builder builder) {
        super(
                builder.id,
                builder.name,
                builder.description,
                builder.type,
                builder.status,
                requireValue(builder.evaluationCost, "evaluationCost"));
        this.vendor = requireText(builder.vendor, "vendor");
        this.licenseType = requireText(builder.licenseType, "licenseType");
    }

    public String getVendor() {
        return vendor;
    }

    public String getLicenseType() {
        return licenseType;
    }

    @Override
    public String getSummary() {
        return "[EXTERNAL] %s | vendor: %s | license: %s | %s"
                .formatted(getName(), vendor, licenseType, getStatus());
    }

    public static final class Builder {
        private Long id;
        private String name;
        private String description;
        private TechType type;
        private TechStatus status;
        private Double evaluationCost;
        private String vendor;
        private String licenseType;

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

        public Builder vendor(String vendor) {
            this.vendor = vendor;
            return this;
        }

        public Builder licenseType(String licenseType) {
            this.licenseType = licenseType;
            return this;
        }

        public ExternalTechnology build() {
            return new ExternalTechnology(this);
        }
    }
}
