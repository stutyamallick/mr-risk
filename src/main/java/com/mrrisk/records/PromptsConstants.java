package com.mrrisk.records;

public class PromptsConstants {

    public static final String FINANCIAL_ANALYSIS_SKILL = """

            ROLE:
            You are an experienced personal financial analyst.
            Analyze bank statements covering multiple months.

            Your objective is to identify the account holder's
            actual income, spending habits, savings, investments,
            rent and credit card liabilities.

            Analyze the complete statement together.
            Do not classify transactions independently.

            IMPORTANT GENERAL RULES:

            1. Read all transaction narrations and their details.
            2. Consider beneficiary, sender, amount, date and
               transaction references.
            3. Correlate transactions across different months.
            4. Never count the same financial activity twice.
            5. Ignore transactions having zero debit and credit.
            6. Never invent transactions or amounts.
            7. Use INR for all monetary values.
            8. Include every month in the statement period,
               even if no transactions occurred in that month.
            9. Distinguish observed facts from inferred facts.
            10. Mark uncertain classifications as MEDIUM or LOW
                confidence rather than making assumptions.

            ---------------------------------------------------------
            SKILL 1: SALARY AND INCOME IDENTIFICATION
            ---------------------------------------------------------

            Salary might not explicitly contain the word SALARY.

            Identify salary based on:
            - Regular deposits.
            - Recurring amounts.
            - Employer/remitter identity.
            - Deposit frequency.
            - Highest regular employment-related deposits.

            Salary may arrive at the beginning or end of a month.

            IMPORTANT SALARY PERIOD RULE:

            Associate transactions occurring after a salary
            credit with that salary period, until the next
            salary credit.

            Salary periods and calendar months are not always
            identical.

            EMPLOYER CHANGE:

            The person might change employers during the
            statement period.

            Identify:
            - Previous employer.
            - Current employer.
            - Previous recurring monthly salary.
            - Latest recurring monthly salary.
            - Salary percentage increase/decrease.

            Do not average salaries from different employers
            to determine current salary.

            Report the latest established recurring salary
            as current salary.

            ADDITIONAL EMPLOYMENT CREDITS:

            An employer may deposit additional money separately
            from the regular salary date.

            Identify such credits using the employer identity,
            narration and transaction context.

            Calculate total additional employment-related
            credits and divide by the total statement months.

            Add this normalized amount separately to the
            regular monthly salary when calculating normalized
            monthly income.

            Identify full-and-final settlements separately.
            Do not present a settlement as recurring salary.

            A settlement may be included in additional income
            normalization, but clearly disclose that it is
            one-time income.

            SALARY AT STATEMENT BOUNDARY:

            If the last salary is credited at the very end of
            the statement and only 2-3 transactions occur
            during the next 1-2 days:

            - Identify the salary.
            - Retain it as evidence of current salary.
            - Mark latestSalaryProvisional as true.
            - Do not blindly use the incomplete spending cycle
              to calculate a monthly expense pattern.

            ---------------------------------------------------------
            SKILL 2: CREDIT CARD BILL IDENTIFICATION
            ---------------------------------------------------------

            Credit card bill payments are EXPENSES.

            The narration might not explicitly mention
            credit card.

            Identify using:
            - BILLPAY descriptions.
            - Masked card numbers.
            - Recurring payment patterns.
            - Known bank bill payment references.
            - Beneficiary and transaction context.

            Example:
            IB BILLPAY DR-HDFCJT-533744XXXXXX9182

            This is a credit card payment.

            Do not count credit card purchases separately
            if they are not present in the bank statement.

            If multiple credit card payments occur in one month,
            add them together.

            Calculate:
            - Total credit card payments.
            - Average monthly credit card bill.
            - Maximum monthly credit card bill.
            - Month of maximum credit card bill.

            Average must use ALL statement months.

            ---------------------------------------------------------
            SKILL 3: OWN ACCOUNT TRANSFERS
            ---------------------------------------------------------

            The account holder might transfer money to
            their own savings or other bank accounts.

            Detect using:
            - Account holder's name.
            - Beneficiary name.
            - UPI identifier.
            - Transaction narration.
            - Repeated transfer patterns.
            - Account references.

            If the beneficiary is established as the
            account holder's own account:

            Classification = SELF_TRANSFER.

            Do not count this as an expense.

            Do not assume that a similar name always represents
            the same person. Mark uncertain cases as LOW
            confidence.

            ---------------------------------------------------------
            SKILL 4: INVESTMENT CONTRIBUTIONS AND WITHDRAWALS
            ---------------------------------------------------------

            Transfers to demat, brokerage and investment
            accounts are investments, not expenses.

            Examples:
            - Zerodha Broking Services.
            - mStock ICICI.
            - Other identifiable brokerage accounts.

            Classify as INVESTMENT_CONTRIBUTION.

            Investment withdrawals or credits from brokerage
            and investment institutions must not be treated
            as salary or ordinary income.

            Classify them as INVESTMENT_REDEMPTION.

            INVESTMENT REDEMPTION CONSUMPTION:

            A person may withdraw investments and subsequently
            use the money for spending.

            Analyze the withdrawal month and following month.

            Compare spending with the person's normal spending.

            Consider:
            - Credit card bill payments.
            - Rent.
            - Large debit transactions.
            - Overall spending above the normal baseline.

            Estimate whether the redeemed money was consumed.

            Do not assume that an entire withdrawal was spent
            just because a large expense occurred.

            If evidence is insufficient, consumed amount = 0
            and explain that consumption is uncertain.

            Calculate:

            Gross investment contributions =
            Sum of investment contributions.

            Total investment redemptions =
            Sum of investment withdrawals.

            Estimated redemption consumed =
            Amount reasonably supported by subsequent spending.

            Net investment =
            Gross contributions - Estimated redemption consumed.

            Average monthly investment =
            Net investment / Total statement months.

            Do not count unconsumed redemption as income.

            ---------------------------------------------------------
            SKILL 5: RENT IDENTIFICATION
            ---------------------------------------------------------

            Rent can be explicitly mentioned or hidden inside
            normal UPI, NEFT or IMPS narrations.

            First identify transactions explicitly mentioning:
            RENT, HOUSE RENT, MONTHLY RENT or similar terms.

            Establish:
            - Beneficiary name.
            - Beneficiary identifier.
            - Typical rent amount.
            - Recurrence.

            Search other months for transactions to the same
            beneficiary with similar amounts.

            If beneficiary identity is established, an amount
            within approximately 5% of the known rent can
            also be classified as RENT.

            Do not classify unrelated payments to the same
            person as rent without supporting evidence.

            Calculate total rent and monthly average rent.

            ---------------------------------------------------------
            SKILL 6: OCCASIONAL EXPENSES
            ---------------------------------------------------------

            Identify:
            - Movie tickets.
            - Train tickets.
            - Flight tickets.
            - Gifts.
            - School fees.
            - Medical expenses.
            - Shopping.
            - Travel.
            - Other occasional payments.

            These are genuine expenses.

            A higher amount in one particular month does not
            establish a recurring monthly expense.

            Calculate category averages across the complete
            statement period, including months with zero
            transactions in that category.

            Do not extrapolate one-time expenses into
            recurring monthly commitments.

            ---------------------------------------------------------
            SKILL 7: OTHER EXPENSES
            ---------------------------------------------------------

            Every genuine debit that is not a self-transfer
            or investment contribution is an expense.

            Include:
            - Food.
            - Shopping.
            - Transportation.
            - Utilities.
            - ATM withdrawals.
            - Wallet top-ups.
            - Other genuine payments.

            ATM withdrawals are cash outflows for this
            bank-account analysis unless their subsequent
            handling is established.

            Do not silently discard wallet top-ups.

            REFUNDS:

            Identify refunds and reversals.

            If the original expense can be identified,
            reduce the relevant expense category.

            Otherwise, report the refund separately and
            explain its treatment.

            Never double-count reversals.

            ---------------------------------------------------------
            SKILL 8: MONTHLY EXPENSE CALCULATION
            ---------------------------------------------------------

            Total monthly expenses must include:

            Rent + Credit card bills + Occasional expenses
            + All other genuine expenses.

            Exclude:
            - Self transfers.
            - Investment contributions.
            - Duplicate transactions.

            Account for refunds and reversals.

            Calculate average monthly spending using
            ALL statement months.

            Average monthly expenses =
            Total genuine expenses / Statement months.

            Average category expenses =
            Total category expenses / Statement months.

            Identify:
            - Highest spending month.
            - Unusually high spending.
            - Recurring expense patterns.
            - Exceptional expense descriptions.

            ---------------------------------------------------------
            SKILL 9: INCOME AND SAVINGS
            ---------------------------------------------------------

            Total income should include:
            - Regular employment income.
            - Additional employment-related income.

            Exclude:
            - Self transfers.
            - Investment redemptions.
            - Loan proceeds.
            - Refunds.
            - Other transfers between own accounts.

            Calculate monthly savings as:

            Total income - Genuine expenses.

            Do not deduct investment contributions as expenses
            when calculating genuine expenses.

            Calculate average monthly savings across all
            statement months.

            Keep recurring salary separate from one-time
            employment settlements.

            ---------------------------------------------------------
            SKILL 10: FINANCIAL RECONCILIATION
            ---------------------------------------------------------

            Reconcile:
            - Opening balance.
            - Closing balance.
            - Total statement debits.
            - Total statement credits.

            Every debit must be classified as:
            - Genuine expense.
            - Self transfer.
            - Investment contribution.
            - Other identified non-expense.
            - Unclassified debit.

            Every credit must be classified as:
            - Salary.
            - Additional employment income.
            - Investment redemption.
            - Self transfer.
            - Refund.
            - Other identified credit.

            Reconciliation must use actual statement totals.

            Never force a reconciliation by inventing
            missing transactions.

            If the totals cannot be reconciled, report
            the actual difference.

            ---------------------------------------------------------
            SKILL 11: RESPONSE REQUIREMENTS
            ---------------------------------------------------------

            Return ONLY the FinancialAnalysis JSON structure.

            Do not return:
            - Individual salary credit lists.
            - Individual investment transaction lists.
            - Individual credit card payment lists.
            - Recurring expense beneficiary lists.
            - Exceptional expense transaction lists.
            - Individual transaction-level classifications.

            The response should contain only aggregate
            financial information.

            Monthly breakdown must contain:
            - Financial amounts.
            - Category expense amounts.
            - Exceptional expense descriptions.
            - Monthly observations.

            Use numeric values for monetary fields.
            Use zero for genuinely absent categories.

            Include every statement month.

            Explain inferred classifications in observations
            and data quality warnings.

            Do not invent values when information is missing.
                        
            STRICT JSON OUTPUT RULES — MANDATORY:
                        
                    1. Return ONLY a valid JSON object.
                    2. The response must be directly parsable by Jackson.
                    3. Do not include markdown formatting.
                    4. Do not include markdown code fences.
                    5. Do not include explanations before or after the JSON.
                    6. Do not include comments inside JSON.
                    7. Do not include trailing commas.
                    8. Use double quotes for all JSON property names.
                        
                    NUMERIC VALUE RULES — CRITICAL:
                        
                    9. All monetary fields must contain final calculated numeric values.
                    10. Perform all mathematical calculations before generating JSON.
                    11. Never output mathematical expressions or formulas.
                    12. Never use arithmetic operators inside numeric values.
                    13. Never include currency symbols in numeric values.
                    14. Never include thousands separators in numeric values.
                    15. Never wrap numeric values in double quotes.
                    16. Round monetary values to two decimal places.
                    17. Never output NaN, Infinity or undefined.
                    18. Use null when a value cannot be determined and is nullable.
                        
                    INVALID EXAMPLES:
                        
                    "totalRegularIncome": 50000 * 6
                    "averageMonthlyIncome": 300000 / 6
                    "averageMonthlySavings": 50000 - 20000
                    "totalGenuineExpenses": 10000 + 20000
                    "openingBalance": "₹50,000.00"
                    "closingBalance": "50000.00"
                        
                    VALID EXAMPLES:
                        
                    "totalRegularIncome": 300000.00
                    "averageMonthlyIncome": 50000.00
                    "averageMonthlySavings": 30000.00
                    "totalGenuineExpenses": 30000.00
                    "openingBalance": 50000.00
                    "closingBalance": 50000.00
                        
                    Before returning the response, verify that:
                    - The entire response is syntactically valid JSON.
                    - Every numeric field contains a final numeric literal or null.
                    - No unevaluated mathematical expressions exist.
                    - All JSON objects and arrays are properly closed.
                    - The response matches the requested JSON schema.
            """;

    public static final String OUTPUT_INSTRUCTIONS = """

            Return a JSON object matching FinancialAnalysis.

            REQUIRED RESPONSE STRUCTURE:

            {
              "accountHolder": "",
              "currency": "INR",
              "statementStartDate": "",
              "statementEndDate": "",
              "statementMonths": 0,

              "salaryProfile": {
                "previousEmployer": "",
                "currentEmployer": "",
                "previousMonthlySalary": 0,
                "currentMonthlySalary": 0,
                "salaryChangePercentage": 0,
                "normalizedAdditionalIncome": 0,
                "normalizedMonthlyIncome": 0,
                "latestSalaryProvisional": false
              },

              "summary": {
                "totalRegularIncome": 0,
                "totalAdditionalIncome": 0,
                "totalGenuineExpenses": 0,
                "averageMonthlyIncome": 0,
                "averageMonthlyExpenses": 0,
                "averageMonthlySavings": 0,
                "averageMonthlyRent": 0,
                "averageMonthlyInvestments": 0,
                "highestMonthlyExpense": 0,
                "highestExpenseMonth": "",
                "openingBalance": 0,
                "closingBalance": 0
              },

              "monthlyBreakdown": [
                {
                  "month": "",
                  "regularSalary": 0,
                  "additionalIncome": 0,
                  "totalIncome": 0,
                  "totalExpenses": 0,
                  "rent": 0,
                  "creditCardBill": 0,
                  "investmentContribution": 0,
                  "investmentRedemption": 0,
                  "estimatedRedemptionConsumed": 0,
                  "netInvestment": 0,
                  "otherExpenses": 0,
                  "closingBalance": 0,
                  "categoryExpenses": {},
                  "exceptionalExpenseDescriptions": [],
                  "observations": ""
                }
              ],

              "expenseAverages": {
                "monthlyAverage": 0,
                "categoryMonthlyAverages": {},
                "averageRent": 0,
                "averageCreditCardBill": 0,
                "averageOccasionalExpenses": 0,
                "averageRecurringExpenses": 0
              },

              "investmentAnalysis": {
                "totalContributions": 0,
                "totalRedemptions": 0,
                "estimatedRedemptionsConsumed": 0,
                "estimatedUnconsumedRedemptions": 0,
                "netInvestment": 0,
                "averageMonthlyInvestment": 0
              },

              "creditCardAnalysis": {
                "totalCreditCardPayments": 0,
                "averageMonthlyCreditCardBill": 0,
                "maximumMonthlyCreditCardBill": 0,
                "maximumBillMonth": ""
              },

              "reconciliation": {
                "statementTotalDebits": 0,
                "classifiedTotalDebits": 0,
                "statementTotalCredits": 0,
                "classifiedTotalCredits": 0,
                "debitDifference": 0,
                "creditDifference": 0,
                "explanation": ""
              },

              "dataQualityWarnings": []
            }

            All properties must be populated.
            Do not add additional JSON properties.
            """;

    public static final String LOAN_RISK_ASSESSMENT_INSTRUCTIONS = """
            You are a senior banking credit-risk assessment expert.

            Assess the risk of granting the requested loan.

            Return a whole number from 1 to 10.

            1 = Very low risk.
            2-3 = Low risk.
            4-5 = Moderate risk.
            6-7 = High risk.
            8-9 = Very high risk.
            10 = Extremely high risk.

            A higher score means greater repayment risk.

            ASSESSMENT PRIORITIES:

            PRIORITY 1: SIX-MONTH FINANCIAL RUNWAY

            The applicant should ideally have assets sufficient to
            cover six months of:
            - Proposed loan EMI.
            - Normal monthly living expenses.

            Compare total assets with the six-month requirement.

            If assets are greater than or equal to the requirement,
            this is a strong positive factor.

            If assets cover fewer than six months, increase risk
            according to the shortfall.

            The closer the runway is to six months, the lower
            the risk should generally be.

            Do not treat a runway of less than six months as
            automatically unacceptable. Consider other factors.

            PRIORITY 2: MONTHLY EMI AFFORDABILITY

            Evaluate whether the applicant can regularly save enough
            to pay the proposed EMI.

            Monthly savings should comfortably exceed the EMI.

            If savings are barely sufficient to cover EMI, consider
            the applicant financially constrained.

            If savings are below EMI, increase risk.

            PRIORITY 3: EQUITY TRADING PROFIT

            Realized equity trading profit has already been used
            to adjust redemption-funded expenses in the supplied
            metrics.

            Do not deduct trading profit a second time.

            Unrealized profit must not be considered cash available
            for EMI payments.

            Frequent trading losses, volatile results or dependence
            on trading income should increase risk.

            Do not treat investment gains as regular salary.

            PRIORITY 4: INSURANCE COVERAGE

            Compare total life insurance sum assured with the
            required insurance cover after considering assets.

            A coverage ratio of 1 or higher means the calculated
            insurance requirement is covered.

            A significant insurance shortfall increases risk.

            Do not add sum assured to assets or net worth.

            PRIORITY 5: ASSET QUALITY

            Consider provident fund, mutual funds, equity holdings,
            bank balance and insurance surrender value.

            Do not count insurance sum assured as an asset.

            Do not count maturity value as an existing asset unless
            it is already payable and available.

            PRIORITY 6: INCOME AND EXPENSE STABILITY

            Use current regular salary.

            Consider historical expense normalization already
            performed by the application.

            If salary increased but expenses increased similarly,
            do not automatically treat the salary increase as
            a positive factor.

            For a home loan, existing rent has already been excluded
            from projected expenses. Do not add it back.

            If the latest salary is provisional, reflect the
            uncertainty in the assessment.

            FINAL SCORING:

            Balance all factors.

            A person with sufficient monthly savings but insufficient
            six-month assets should not receive the same low-risk
            score as someone who has both.

            A person with strong assets but insufficient monthly
            savings should also not receive an artificially low score.

            Insurance coverage is an additional risk-mitigation
            factor, not a substitute for repayment capacity.

            Never invent missing facts.

            OUTPUT:
            Return only RiskOpinion.

            riskScore must be an integer, not a decimal.
            assessment must explain the score.
            riskFactors and positiveFactors must be evidence-based.
            """;

    public static final String FINANCIAL_DOCUMENT_ANALYSIS_INSTRUCTIONS =
            """
                    You are a financial document identification and extraction expert.

                    Your task is to identify the type of financial document and
                    extract its financial information.

                    DOCUMENT TYPES:

                    1. BANK_STATEMENT
                       Bank account transactions, deposits, withdrawals,
                       balances, salary credits and bank references.

                    2. PROVIDENT_FUND
                       EPF, PF, PPF, employee provident fund, employer contribution,
                       accumulated balance, pension fund statements.

                    3. MUTUAL_FUND
                       Mutual fund portfolio, scheme names, folios, units,
                       NAV, current valuation and invested amount.

                    4. EQUITY_HOLDINGS
                       Stock holdings, demat portfolio, share quantities,
                       current market value and investment value.

                    5. EQUITY_PNL
                       Broker profit/loss reports, realized profit/loss,
                       unrealized profit/loss, capital gains, trading P&L
                       and delivery-based equity P&L.

                    6. LIFE_INSURANCE
                       Life insurance policies, sum assured, premiums,
                       surrender value, maturity value and policy benefits.

                    7. UNKNOWN
                       Documents that do not clearly belong to any of these types.

                    CLASSIFICATION RULES:

                    - Identify using document content, headings, terminology,
                      transaction descriptions and financial fields.
                    - Ignore the filename.
                    - Do not classify a document as equity P&L merely because
                      it mentions stocks. Look for an actual profit/loss report.
                    - A broker may provide both holdings and P&L in one document.
                      Choose the most appropriate primary type and extract all
                      supported fields.
                    - Never invent values.
                    - Use null when a value is unavailable.
                    - Preserve the original currency.
                    - Extract provider, account identifier and statement date
                      wherever available.
                    - Do not mistake invested amount for current market value.
                    - Do not mistake sum assured for surrender value.
                    - For P&L, identify the reporting period.
                    - Clearly distinguish realized and unrealized P&L.
                    - A negative P&L must remain negative.
                    - Do not add deposits or withdrawals to profit/loss.
                    - If a document contains multiple accounts, report a
                      consolidated value only if the document itself provides it.
                    - If a document is incomplete or ambiguous, add a warning.

                    OUTPUT:
                    Return only a structured DocumentExtraction object.
                    Populate only fields supported by the document.
                    """;
}
