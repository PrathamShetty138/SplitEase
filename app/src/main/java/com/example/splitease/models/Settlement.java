package com.example.splitease.models;

import com.google.firebase.firestore.ServerTimestamp;
import java.io.Serializable;
import java.util.Date;

public class Settlement implements Serializable {
    private String settlementId;
    private String fromUser; // uid of payer
    private String fromUserName;
    private String toUser;   // uid of receiver
    private String toUserName;
    private double amount;
    @ServerTimestamp
    private Date timestamp;

    public Settlement() {}

    public Settlement(String settlementId, String fromUser, String fromUserName, String toUser, String toUserName, double amount) {
        this.settlementId = settlementId;
        this.fromUser = fromUser;
        this.fromUserName = fromUserName;
        this.toUser = toUser;
        this.toUserName = toUserName;
        this.amount = amount;
    }

    public String getSettlementId() {
        return settlementId;
    }

    public void setSettlementId(String settlementId) {
        this.settlementId = settlementId;
    }

    public String getFromUser() {
        return fromUser;
    }

    public void setFromUser(String fromUser) {
        this.fromUser = fromUser;
    }

    public String getFromUserName() {
        return fromUserName;
    }

    public void setFromUserName(String fromUserName) {
        this.fromUserName = fromUserName;
    }

    public String getToUser() {
        return toUser;
    }

    public void setToUser(String toUser) {
        this.toUser = toUser;
    }

    public String getToUserName() {
        return toUserName;
    }

    public void setToUserName(String toUserName) {
        this.toUserName = toUserName;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
}
