package com.example.splitease.utils;

import java.io.Serializable;
import java.util.*;

public class DebtSimplifier {

    public static class Transaction implements Serializable {
        public String fromUser;     // Debtor UID (who pays)
        public String fromUserName; // Debtor Name
        public String toUser;       // Creditor UID (who receives)
        public String toUserName;   // Creditor Name
        public double amount;

        public Transaction(String fromUser, String fromUserName, String toUser, String toUserName, double amount) {
            this.fromUser = fromUser;
            this.fromUserName = fromUserName;
            this.toUser = toUser;
            this.toUserName = toUserName;
            this.amount = Math.round(amount * 100.0) / 100.0;
        }

        public String getDisplayText() {
            return fromUserName + " pays " + toUserName;
        }
    }

    /**
     * Greedy Min-Cash Flow algorithm to minimize number of settlement transactions.
     * @param balances Map of UID -> Net balance (positive means they are owed money, negative means they owe money)
     * @param userNames Map of UID -> Display name
     * @return List of simplified transactions
     */
    public static List<Transaction> simplifyDebts(Map<String, Double> balances, Map<String, String> userNames) {
        List<Transaction> transactions = new ArrayList<>();

        List<Map.Entry<String, Double>> debtors = new ArrayList<>();
        List<Map.Entry<String, Double>> creditors = new ArrayList<>();

        for (Map.Entry<String, Double> entry : balances.entrySet()) {
            double bal = Math.round(entry.getValue() * 100.0) / 100.0;
            if (bal < -0.01) {
                debtors.add(new AbstractMap.SimpleEntry<>(entry.getKey(), bal));
            } else if (bal > 0.01) {
                creditors.add(new AbstractMap.SimpleEntry<>(entry.getKey(), bal));
            }
        }

        // Sort debtors ascending (most negative first)
        debtors.sort(Comparator.comparingDouble(Map.Entry::getValue));
        // Sort creditors descending (most positive first)
        creditors.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        int d = 0, c = 0;
        while (d < debtors.size() && c < creditors.size()) {
            Map.Entry<String, Double> debtor = debtors.get(d);
            Map.Entry<String, Double> creditor = creditors.get(c);

            double debit = Math.abs(debtor.getValue());
            double credit = creditor.getValue();
            double minAmount = Math.min(debit, credit);

            String dUid = debtor.getKey();
            String cUid = creditor.getKey();

            String dName = userNames.containsKey(dUid) ? userNames.get(dUid) : "Member (" + dUid.substring(0, Math.min(4, dUid.length())) + ")";
            String cName = userNames.containsKey(cUid) ? userNames.get(cUid) : "Member (" + cUid.substring(0, Math.min(4, cUid.length())) + ")";

            transactions.add(new Transaction(dUid, dName, cUid, cName, minAmount));

            debtor.setValue(debtor.getValue() + minAmount);
            creditor.setValue(creditor.getValue() - minAmount);

            if (Math.abs(debtor.getValue()) < 0.01) d++;
            if (creditor.getValue() < 0.01) c++;
        }

        return transactions;
    }
}
