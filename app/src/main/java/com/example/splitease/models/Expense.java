package com.example.splitease.models;

import com.google.firebase.firestore.ServerTimestamp;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Expense implements Serializable {
    private String expenseId;
    private String title;
    private double amount;
    private String paidBy; // user uid
    private String paidByName; // cached display name
    private List<String> splitMembers = new ArrayList<>();
    private String category = "Food"; // Food, Travel, Stay, Entertainment, Shopping, Other
    private String splitType = "EQUAL"; // EQUAL or EXACT
    private Map<String, Double> exactSplits = new HashMap<>(); // uid -> amount (if splitType is EXACT)
    @ServerTimestamp
    private Date timestamp;

    public Expense() {}

    public Expense(String expenseId, String title, double amount, String paidBy, String paidByName,
                   List<String> splitMembers, String category, String splitType, Map<String, Double> exactSplits) {
        this.expenseId = expenseId;
        this.title = title;
        this.amount = amount;
        this.paidBy = paidBy;
        this.paidByName = paidByName;
        this.splitMembers = splitMembers;
        this.category = category != null ? category : "Food";
        this.splitType = splitType != null ? splitType : "EQUAL";
        this.exactSplits = exactSplits != null ? exactSplits : new HashMap<>();
    }

    public String getExpenseId() {
        return expenseId;
    }

    public void setExpenseId(String expenseId) {
        this.expenseId = expenseId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPaidBy() {
        return paidBy;
    }

    public void setPaidBy(String paidBy) {
        this.paidBy = paidBy;
    }

    public String getPaidByName() {
        return paidByName;
    }

    public void setPaidByName(String paidByName) {
        this.paidByName = paidByName;
    }

    public List<String> getSplitMembers() {
        return splitMembers;
    }

    public void setSplitMembers(List<String> splitMembers) {
        this.splitMembers = splitMembers;
    }

    public String getCategory() {
        return category != null ? category : "Food";
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getSplitType() {
        return splitType != null ? splitType : "EQUAL";
    }

    public void setSplitType(String splitType) {
        this.splitType = splitType;
    }

    public Map<String, Double> getExactSplits() {
        return exactSplits != null ? exactSplits : new HashMap<>();
    }

    public void setExactSplits(Map<String, Double> exactSplits) {
        this.exactSplits = exactSplits;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
}
