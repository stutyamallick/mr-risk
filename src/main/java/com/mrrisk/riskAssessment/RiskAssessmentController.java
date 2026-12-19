package com.mrrisk.riskAssessment;

import com.mrrisk.model.LoanRiskResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RiskAssessmentController {

    private final RiskAssessmentService riskAssessmentService;

    public RiskAssessmentController(RiskAssessmentService riskAssessmentService) {
        this.riskAssessmentService = riskAssessmentService;
    }

    @GetMapping(value="/assess-risk")
    public LoanRiskResponse assessRisk(@RequestParam int customerId) {

        return riskAssessmentService.assess(customerId);
    }
}
