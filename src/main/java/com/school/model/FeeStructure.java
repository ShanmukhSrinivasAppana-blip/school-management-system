package com.school.model;

import java.math.BigDecimal;
import java.sql.Date;

/**
 * Model representing a fee component configured for a class.
 */
public class FeeStructure {
    private Long id;
    private String className;
    private String feeType;
    private BigDecimal amount;
    private Date dueDate;

    public FeeStructure() {}

    public FeeStructure(Long id, String className, String feeType, BigDecimal amount, Date dueDate) {
        this.id = id;
        this.className = className;
        this.feeType = feeType;
        this.amount = amount;
        this.dueDate = dueDate;
    }

    public FeeStructure(String className, String feeType, BigDecimal amount, Date dueDate) {
        this.className = className;
        this.feeType = feeType;
        this.amount = amount;
        this.dueDate = dueDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getFeeType() {
        return feeType;
    }

    public void setFeeType(String feeType) {
        this.feeType = feeType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Date getDueDate() {
        return dueDate;
    }

    public void setDueDate(Date dueDate) {
        this.dueDate = dueDate;
    }

    @Override
    public String toString() {
        return feeType + " - $" + amount + " (" + className + ")";
    }
}
