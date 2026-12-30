package com.mrrisk;

import com.mrrisk.db.entities.Customer;
import com.mrrisk.records.loanRiskAssessment.LoanApplication;
import com.mrrisk.db.repositories.CustomerRepository;
import com.mrrisk.records.reports.FinancialAnalysisReport;
import com.mrrisk.service.FinancialDocumentAnalysisService;
import com.mrrisk.service.LoanRiskAssessmentService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping()
public class MainController {

    private final FinancialDocumentAnalysisService analysisService;
    private final CustomerRepository customerRepository;
    private final LoanRiskAssessmentService loanRiskAssessmentService;

    public MainController(
            FinancialDocumentAnalysisService analysisService, CustomerRepository customerRepository, LoanRiskAssessmentService loanRiskAssessmentService) {
        this.analysisService = analysisService;
        this.customerRepository = customerRepository;
        this.loanRiskAssessmentService = loanRiskAssessmentService;
    }

    @PostMapping(value = "/assessRisk", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> assessRisk(
            @RequestParam("files") List<MultipartFile> files, @RequestParam int customerId)
            throws IOException {

        FinancialAnalysisReport analysisReport =
                analysisService.analyzeDocuments(files);

        Customer customer = customerRepository.findById(customerId).orElseThrow();
        LoanApplication loanApplication = new LoanApplication(
                customer.getLoanAmount(), customer.getLoanType(),
                customer.getMonthlyEmi(), customer.getTenureMonths()
        );

        return ResponseEntity.ok(loanRiskAssessmentService.assessLoanRisk(analysisReport, loanApplication));
    }
}
