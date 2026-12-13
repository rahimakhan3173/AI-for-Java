package com.rk.aiforjavadeveloper.transaction.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.rk.aiforjavadeveloper.transaction.model.DecodedTransaction;
import com.rk.aiforjavadeveloper.transaction.model.FieldMeaning;
import com.rk.aiforjavadeveloper.transaction.model.TransactionRequest;
import com.rk.aiforjavadeveloper.transaction.model.TransactionStatus;
import com.rk.aiforjavadeveloper.transaction.reference.IsoReference;
import com.rk.aiforjavadeveloper.transaction.util.PanMasker;

/** Decodes a validated transaction deterministically; the LLM only narrates on top of this. */
@Component
public class TransactionDecoder {

    public DecodedTransaction decode(TransactionRequest r) {
        String mtiMeaning = IsoReference.mtiMeaning(r.mti());
        String type = IsoReference.processingType(r.processingCode());
        if (type == null) {
            type = mtiMeaning != null ? mtiMeaning : "Unknown transaction";
        }
        boolean reversal = r.mti().startsWith("04");
        String amount = IsoReference.formatAmount(r.amount(), r.currency());

        String responseMeaning = IsoReference.responseMeaning(r.responseCode());
        TransactionStatus status;
        String reason;
        if (r.responseCode() == null) {
            status = TransactionStatus.UNKNOWN;
            reason = "No response code present; this looks like a request that has no outcome yet.";
        } else if (responseMeaning == null) {
            status = TransactionStatus.UNKNOWN;
            reason = "Response code " + r.responseCode() + " is not in the reference table.";
        } else if ("00".equals(r.responseCode())) {
            status = reversal ? TransactionStatus.REVERSED : TransactionStatus.APPROVED;
            reason = "Response code 00: " + (reversal ? "Reversal accepted" : "Approved");
        } else {
            status = TransactionStatus.DECLINED;
            reason = "Response code " + r.responseCode() + ": " + responseMeaning;
        }

        return new DecodedTransaction(type, amount, status, reason, fields(r, mtiMeaning, amount, responseMeaning));
    }

    private static List<FieldMeaning> fields(TransactionRequest r, String mtiMeaning, String amount,
                                             String responseMeaning) {
        List<FieldMeaning> fields = new ArrayList<>();
        fields.add(new FieldMeaning("MTI " + r.mti(), mtiMeaning != null ? mtiMeaning : "Unrecognised message type"));
        if (r.pan() != null) {
            fields.add(new FieldMeaning("DE 2 = " + PanMasker.mask(r.pan()), "Card number (masked)"));
        }
        if (r.processingCode() != null) {
            String p = IsoReference.processingType(r.processingCode());
            fields.add(new FieldMeaning("DE 3 = " + r.processingCode(),
                    "Processing code: " + (p != null ? p : "unrecognised")));
        }
        if (r.amount() != null) {
            fields.add(new FieldMeaning("DE 4 = " + r.amount(), "Amount in minor units = " + amount));
        }
        if (r.stan() != null) {
            fields.add(new FieldMeaning("DE 11 = " + r.stan(), "System trace audit number"));
        }
        if (r.responseCode() != null) {
            fields.add(new FieldMeaning("DE 39 = " + r.responseCode(),
                    "Response code: " + (responseMeaning != null ? responseMeaning : "not in reference table")));
        }
        if (r.terminalId() != null) {
            fields.add(new FieldMeaning("DE 41 = " + r.terminalId(), "Terminal ID"));
        }
        if (r.merchantId() != null) {
            fields.add(new FieldMeaning("DE 42 = " + r.merchantId(), "Merchant ID"));
        }
        if (r.currency() != null) {
            String alpha = IsoReference.currencyAlpha(r.currency());
            fields.add(new FieldMeaning("DE 49 = " + r.currency(),
                    "Currency: " + (alpha != null ? alpha : "not in reference table")));
        }
        return List.copyOf(fields);
    }
}
