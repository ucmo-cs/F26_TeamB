package com.example.demo.service;

import com.example.demo.domain.Loan;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
@AllArgsConstructor
public class LoanPaymentCalculationService {
    public void calculatePayoffDateAndTotal(Loan loan, String paymentFrequency){
        int recurring;        // This is the number of payments per year
        if(paymentFrequency.equals("Monthly")){
            recurring = 12;
        }
        else if(paymentFrequency.equals("Bi-weekly")){
            recurring = 26;
        }
        else{   // Defaults to Weekly should not correct string for payment frequency be provided
            recurring = 52; // Weekly
        }

        Long remainingBalance = loan.getRemainingBalance();
        LocalDate currentDate = loan.getLoanDate();
        Long paymentAmount = loan.getScheduledPaymentAmount();
        double interest = loan.getInterestRate() / 100.0; // This fixes error where entering 0.05 was 5% and 5% was actually 500%
        LocalDate payoffDate = loan.getLoanEndDate();
        long totalPlusInterest = 0;
        int paymentsMade = 0;

        // Ensure that a loan six months into being paid off actually has 6 less months to pay
        int totalPayments = (int) Math.ceil(loan.getMonthsToEndDate() * recurring / 12.0);
        int paymentsPassed = (int) Math.max(0, recurring == 12 ? ChronoUnit.MONTHS.between(loan.getLoanDate(), LocalDate.now()) : ChronoUnit.WEEKS.between(loan.getLoanDate(), LocalDate.now()) * recurring / 52); // Payments already due since the loan date
        int paymentsLeft = Math.max(1, totalPayments - paymentsPassed); // Only spread the balance over the payments left (at least 1, so no divide by zero)
        paymentsMade = paymentsPassed; // Payoff date is counted from the loan date, so start after the payments already passed

        // Amoritization formula (partial). 1 Problem. It is not setup for years. Instead of recurring it needs to be total number of payments.
        double periodicInterest = interest / recurring; // This adjusts interest so that payment amount is geared for 1 year.
        paymentAmount = (long) Math.ceil(remainingBalance * ((periodicInterest * Math.pow(1 + periodicInterest, paymentsLeft)) / (Math.pow(1 + periodicInterest, paymentsLeft) - 1)));
        // Past the payoff-by date (loanDate + monthsToEndDate): the whole remaining balance
        // is due now in one payment. No interest, and the same for Monthly/Bi-weekly/Weekly.
        boolean pastPayoffDate = paymentsPassed >= totalPayments || LocalDate.now().isAfter(loan.getLoanDate().plusMonths(loan.getMonthsToEndDate())); // Also true on the last payment's due date
        if (pastPayoffDate) {
            loan.setMinimumScheduledPaymentAmount(remainingBalance);
            loan.setScheduledPaymentAmount(remainingBalance);
            loan.setTotalAndInterest(remainingBalance);
            loan.setLoanEndDate(LocalDate.now());
            return; // skip the schedule/interest loop below
        }
        loan.setMinimumScheduledPaymentAmount(paymentAmount);

        if (paymentAmount > loan.getScheduledPaymentAmount()){
            loan.setScheduledPaymentAmount(paymentAmount);
        }
        else{
            paymentAmount = loan.getScheduledPaymentAmount(); // This gets the greater set payment amount
            loan.setScheduledPaymentAmount(paymentAmount);
        }

        while(true) {
            if (remainingBalance <= 0) {
                totalPlusInterest += remainingBalance; // if remaining balance a negative remove from total amount paid since not paid
                // Rounding has to be earlier Math.round(totalPlusInterest); // Round it so that it is a dollar.
                loan.setLoanEndDate(recurring == 12 ? loan.getLoanDate().plusMonths(paymentsMade) : loan.getLoanDate().plusWeeks(paymentsMade * 52L / recurring)); // Monthly: whole months. Bi-weekly/weekly: whole weeks (26 bi-weekly payments = 364 days, not 365)
                loan.setTotalAndInterest(totalPlusInterest);
                break;
            }
            paymentsMade += 1;
            if (recurring == 12) {
                currentDate = currentDate.plusMonths(1);
            } else if (recurring == 26) {
                currentDate = currentDate.plusWeeks(2);
            } else {
                currentDate = currentDate.plusWeeks(1);
            }
            remainingBalance += Math.round(remainingBalance * (interest / recurring)); // annual interest so only a twelfth of interest is applied in a month
            remainingBalance -= paymentAmount;
            totalPlusInterest += paymentAmount;
        }
    }
}
