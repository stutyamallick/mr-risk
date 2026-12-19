package com.mrrisk.customerOnboarding;

import com.mrrisk.model.Customer;
import com.mrrisk.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;

@Service
public class OnboardingService {
    private final DocumentNormalizerService documentNormalizerService;
    private final DocumentParserService documentParserService;
    private final CustomerRepository customerRepository;

    public OnboardingService(
            DocumentNormalizerService documentNormalizerService,
            DocumentParserService documentParserService,
            CustomerRepository customerRepository) {

        this.documentNormalizerService = documentNormalizerService;
        this.documentParserService = documentParserService;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public String onboard(int customerId, MultipartFile bankStatementFile, MultipartFile equityStatementFile) {

        Customer customer = customerRepository.findById(customerId).orElseThrow();

        String bankStatementText = extractText(bankStatementFile);
        String bankTextNormalised = documentNormalizerService.normalizeBankStatement(bankStatementText);
        String bankDataJson = documentParserService.extractBankDataJson(bankTextNormalised);

        String equityStatementText = extractText(equityStatementFile);
        String equityTextNormalised = documentNormalizerService.normalizeEquityHoldings(equityStatementText);
        String equityDataJson = documentParserService.extractEquityDataJson(equityTextNormalised);

        customer.setBankDataJson(bankDataJson);
        customer.setEquityDataJson(equityDataJson);

        return "Customer Onboarded with Data";
    }

    @Transactional
    public Customer updateLoanRequest(
            int customerId, BigDecimal loanAmount, BigDecimal annualInterestRate,
            int tenureMonths, BigDecimal monthlyEmi, String loanType) {

        Customer customer = customerRepository.findById(customerId).orElseThrow();

        customer.setLoanAmount(loanAmount);
        customer.setAnnualInterestRate(annualInterestRate);
        customer.setTenureMonths(tenureMonths);
        customer.setMonthlyEmi(monthlyEmi);
        customer.setLoanType(loanType);

        return customer;
    }

    private String extractText(MultipartFile file) {

        try (PDDocument document = Loader.loadPDF(file.getBytes())) {
            String text = new PDFTextStripper().getText(document);

            if (text == null || text.isBlank())
                throw new IllegalArgumentException("No selectable text found in " + file.getOriginalFilename() + ". Scanned PDFs need OCR before upload.");

            return text;

        } catch (IOException e) {
            throw new IllegalArgumentException("Unable to read PDF: " + file.getOriginalFilename(), e);
        }
    }
}
