package software.ulpgc.moneycalculator.architecture.io;

import software.ulpgc.moneycalculator.architecture.model.Currency;

public interface ExchangeRateLoader {

    double load(Currency from, Currency to);
}
