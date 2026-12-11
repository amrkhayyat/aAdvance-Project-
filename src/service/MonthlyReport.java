package service;

import model.Money;

import java.math.BigDecimal;
import java.time.YearMonth;

public record MonthlyReport(YearMonth month, BigDecimal occupancyRate, Money revenue) {
}
