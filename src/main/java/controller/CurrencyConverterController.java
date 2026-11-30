package controller;

import dao.CurrencyDao;
import entity.Currency;
import view.CurrencyConverterView;

import java.util.Locale;

public class CurrencyConverterController {
    private final CurrencyConverterView view;
    private final CurrencyDao currencyDao = new CurrencyDao();

    public CurrencyConverterController(CurrencyConverterView view) {
        this.view = view;
    }

    public void loadCurrencies() {
        try {
            view.setCurrencies(currencyDao.getAllCurrencies());
        } catch (RuntimeException e) {
            view.showError("Cannot load currencies. Check MariaDB and the connection settings.");
        }
    }

    public boolean addCurrency(String abbreviation, String name, String rateText) {
        abbreviation = abbreviation.trim().toUpperCase(Locale.ROOT);
        name = name.trim();
        if (!abbreviation.matches("[A-Z]{3}") || name.isEmpty() || name.length() > 50) {
            view.showAddError("Enter a 3-letter code and a name of 1 to 50 characters.");
            return false;
        }

        double rate;
        try {
            rate = Double.parseDouble(rateText.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            view.showAddError("Enter a numeric rate, for example 1.25.");
            return false;
        }
        // Match the existing DECIMAL(10,5) database column.
        if (!Double.isFinite(rate) || rate < 0.00001 || rate > 99999.99999) {
            view.showAddError("Enter a rate between 0.00001 and 99999.99999.");
            return false;
        }

        try {
            for (Currency currency : currencyDao.getAllCurrencies()) {
                if (currency.getAbbreviation().equalsIgnoreCase(abbreviation)) {
                    view.showAddError("That currency code already exists.");
                    return false;
                }
            }
            currencyDao.persist(new Currency(abbreviation, name, rate));
            return true;
        } catch (RuntimeException e) {
            view.showAddError("Cannot save currency. Check MariaDB and INSERT permission.");
            return false;
        }
    }

    public void convert() {
        Currency from = view.getSourceCurrency();
        Currency to = view.getTargetCurrency();
        if (from == null || to == null) {
            // Retry loading if the database was unavailable at startup.
            loadCurrencies();
            return;
        }

        double amount;
        try {
            String input = view.getAmount().trim().replace(',', '.');
            amount = Double.parseDouble(input);
        } catch (NumberFormatException e) {
            view.showError("Enter a number, for example 12.50.");
            return;
        }

        if (!Double.isFinite(amount) || amount < 0) {
            view.showError("Enter a valid amount of zero or more.");
            return;
        }

        try {
            double fromRate = currencyDao.getExchangeRate(from.getAbbreviation());
            double toRate = currencyDao.getExchangeRate(to.getAbbreviation());
            if (fromRate <= 0 || toRate <= 0) {
                view.showError("Exchange rates must be greater than zero.");
                return;
            }
            double amountInEuros = amount / fromRate;
            double result = amountInEuros * toRate;

            if (!Double.isFinite(result)) {
                view.showError("The amount is too large. Enter a smaller amount.");
                return;
            }
            view.showResult(String.format(Locale.ROOT, "%.2f", result));
        } catch (RuntimeException e) {
            view.showError("Cannot read exchange rates. Check MariaDB and the connection settings.");
        }
    }
}
