package com.mrrisk.riskAssessment;

import com.mrrisk.agent.LoanRiskSupervisor;
import com.mrrisk.model.BankStatementData;
import com.mrrisk.model.EquityStatementData;
import com.mrrisk.model.LoanRequest;
import com.mrrisk.model.LoanRiskResponse;
import com.mrrisk.model.Customer;
import com.mrrisk.repository.CustomerRepository;
import com.mrrisk.service.FinancialDocumentParser;
import org.springframework.stereotype.Service;

@Service
public class RiskAssessmentService {

    private final LoanRiskSupervisor supervisor;
    private final CustomerRepository customerRepository;
    private final FinancialDocumentParser parser;

    public RiskAssessmentService(LoanRiskSupervisor supervisor, CustomerRepository customerRepository, FinancialDocumentParser parser) {
        this.supervisor = supervisor;
        this.customerRepository = customerRepository;
        this.parser = parser;
    }

    public LoanRiskResponse assess(int customerId){

        Customer customer = customerRepository.findById(customerId).orElseThrow();

        BankStatementData bankStatementData = parser.extractBankStatement(customer.getBankDataJson());
        EquityStatementData equityStatementData = parser.extractEquityStatement(customer.getEquityDataJson());


        return supervisor.assessRisk(
                bankStatementData,
                equityStatementData,
                new LoanRequest(
                        customer.getLoanAmount(),customer.getAnnualInterestRate(),
                        customer.getTenureMonths(),customer.getMonthlyEmi(), customer.getLoanType()
                ),
                customer.getAnnualInterestRate(),
                customer.getTenureMonths());
    }
}
