package com.mrrisk.customerOnboarding;

import com.mrrisk.model.Customer;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@RestController
public class OnboardingController {

    private final OnboardingService onboardingService;

    public OnboardingController(OnboardingService onboardingService) {
        this.onboardingService = onboardingService;
    }



    @PostMapping(value="/uploadData", consumes= MediaType.MULTIPART_FORM_DATA_VALUE, produces=MediaType.APPLICATION_JSON_VALUE)
    public String onboardCustomer(
            @RequestPart("bankStatement") MultipartFile bankStatement,
            @RequestPart("equityStatement") MultipartFile equityStatement,
            @RequestParam int customerId) {

        return onboardingService.onboard(customerId, bankStatement, equityStatement);
    }

    @GetMapping(value="/updateLoanRequest")
    public Customer updateCustomerLoanRequest(@RequestParam int customerId,
                               @RequestParam BigDecimal loanAmount,
                               @RequestParam BigDecimal annualInterestRate,
                               @RequestParam int tenureMonths,
                               @RequestParam BigDecimal monthlyEmi,
                               @RequestParam String loanType) {

        return onboardingService.updateLoanRequest(
                customerId, loanAmount, annualInterestRate, tenureMonths, monthlyEmi, loanType);
    }
}
