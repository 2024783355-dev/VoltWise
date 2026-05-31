package com.aliesa.voltwise;

import android.widget.EditText;
import android.widget.TextView;

public class InputValidator {

    // Validate units input
    public static boolean isValidUnits(String unitsStr, TextView errorView) {
        if (unitsStr == null || unitsStr.trim().isEmpty()) {
            errorView.setText("⚠ Please enter the number of electricity units used");
            return false;
        }

        try {
            int units = Integer.parseInt(unitsStr);
            if (units < 1) {
                errorView.setText("⚠ Units must be at least 1 kWh");
                return false;
            }
            if (units > 1000) {
                errorView.setText("⚠ Units cannot exceed 1000 kWh");
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorView.setText("⚠ Please enter a valid number");
            return false;
        }
    }

    // Format currency
    public static String formatCurrency(double amount) {
        return String.format("RM %.2f", amount);
    }
}