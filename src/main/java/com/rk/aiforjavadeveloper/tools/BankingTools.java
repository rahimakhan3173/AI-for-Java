package com.rk.aiforjavadeveloper.tools;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import com.rk.aiforjavadeveloper.transaction.reference.IsoReference;

/**
 * Methods the model is allowed to call. The model never runs this code itself:
 * it asks for a call by name + arguments, Spring AI invokes the method, and the
 * return value is sent back to the model to write the final answer.
 */
@Component
public class BankingTools {

    // Fake data for learning. In a real app this would be a repository / service call.
    private static final Map<String, BigDecimal> BALANCES = Map.of(
            "ACC-1001", new BigDecimal("2500.75"),
            "ACC-1002", new BigDecimal("120.00"),
            "ACC-1003", new BigDecimal("98000.50"));

    // Fixed rates against USD. A real app would call an FX provider.
    private static final Map<String, BigDecimal> USD_RATES = Map.of(
            "USD", new BigDecimal("1.00"),
            "EUR", new BigDecimal("0.92"),
            "GBP", new BigDecimal("0.79"),
            "INR", new BigDecimal("83.10"),
            "JPY", new BigDecimal("151.30"));

    /** Private data: the model cannot know this, so it must call the tool. */
    @Tool(description = "Get the current balance of a bank account in USD. Use when the user asks how much money is in an account.")
    public String getBalance(
            @ToolParam(description = "The account id, for example ACC-1001") String accountId) {
        BigDecimal balance = accountId == null ? null : BALANCES.get(accountId.trim().toUpperCase());
        if (balance == null) {
            return "No account found with id " + accountId;
        }
        return "Balance of " + accountId + " is USD " + balance.toPlainString();
    }

    /** Live-style data: rates change, so the model must not guess them. */
    @Tool(description = "Convert an amount from one currency to another using the current FX rate. Supported currencies: USD, EUR, GBP, INR, JPY.")
    public String convertCurrency(
            @ToolParam(description = "The amount to convert, for example 100") BigDecimal amount,
            @ToolParam(description = "Source currency, 3-letter ISO code such as USD") String from,
            @ToolParam(description = "Target currency, 3-letter ISO code such as INR") String to) {
        BigDecimal fromRate = from == null ? null : USD_RATES.get(from.trim().toUpperCase());
        BigDecimal toRate = to == null ? null : USD_RATES.get(to.trim().toUpperCase());
        if (amount == null || fromRate == null || toRate == null) {
            return "Cannot convert: supported currencies are " + USD_RATES.keySet();
        }
        BigDecimal result = amount.divide(fromRate, 10, RoundingMode.HALF_UP)
                .multiply(toRate)
                .setScale(2, RoundingMode.HALF_UP);
        return amount.toPlainString() + " " + from.toUpperCase() + " = " + result.toPlainString() + " " + to.toUpperCase();
    }

    /** Authoritative reference data: reuses the project's existing ISO 8583 table. */
    @Tool(description = "Look up the meaning of an ISO 8583 response code (field 39), such as 00, 05 or 51.")
    public String explainResponseCode(
            @ToolParam(description = "The two-digit response code, for example 51") String code) {
        String meaning = IsoReference.responseMeaning(code == null ? null : code.trim());
        return meaning == null ? "Unknown response code " + code : "Response code " + code + " means: " + meaning;
    }
}
