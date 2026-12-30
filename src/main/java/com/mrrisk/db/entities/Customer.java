package com.mrrisk.db.entities;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @Column(name = "id", nullable = false)
    private int id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "loan_type", nullable = false)
    private String loanType;

    @Column(name = "loan_amount", nullable = false)
    private BigDecimal loanAmount;

    @Column(name = "annual_interest_rate", nullable = false)
    private BigDecimal annualInterestRate;

    @Column(name = "tenure_months", nullable = false)
    private int tenureMonths;

    @Column(name = "monthly_emi", nullable = false)
    private BigDecimal monthlyEmi;

    @Lob
    @Column(name = "bank_data_json")
    private String bankDataJson;

    @Lob
    @Column(name = "equity_data_json")
    private String equityDataJson;

    public Customer() {
    }

    public Customer(int id, String name, String loanType, BigDecimal loanAmount, BigDecimal annualInterestRate, int tenureMonths, BigDecimal monthlyEmi, String parsedBankStatement, String parsedEquityHoldingStatement) {
        this.id = id;
        this.name = name;
        this.loanType = loanType;
        this.loanAmount = loanAmount;
        this.annualInterestRate = annualInterestRate;
        this.tenureMonths = tenureMonths;
        this.monthlyEmi = monthlyEmi;
        this.bankDataJson = parsedBankStatement;
        this.equityDataJson = parsedEquityHoldingStatement;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLoanType() {
        return loanType;
    }

    public void setLoanType(String loanType) {
        this.loanType = loanType;
    }

    public BigDecimal getLoanAmount() {
        return loanAmount;
    }

    public void setLoanAmount(BigDecimal loanAmount) {
        this.loanAmount = loanAmount;
    }

    public BigDecimal getAnnualInterestRate() {
        return annualInterestRate;
    }

    public void setAnnualInterestRate(BigDecimal annualInterestRate) {
        this.annualInterestRate = annualInterestRate;
    }

    public int getTenureMonths() {
        return tenureMonths;
    }

    public void setTenureMonths(int tenureMonths) {
        this.tenureMonths = tenureMonths;
    }

    public BigDecimal getMonthlyEmi() {
        return monthlyEmi;
    }

    public void setMonthlyEmi(BigDecimal monthlyEmi) {
        this.monthlyEmi = monthlyEmi;
    }

    public String getBankDataJson() {
        return bankDataJson;
    }

    public void setBankDataJson(String bankDataJson) {
        this.bankDataJson = bankDataJson;
    }

    public String getEquityDataJson() {
        return equityDataJson;
    }

    public void setEquityDataJson(String equityDataJson) {
        this.equityDataJson = equityDataJson;
    }
}
