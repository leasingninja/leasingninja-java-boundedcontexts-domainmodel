package io.leasingninja.riskassessment.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.leasingninja.riskassessment.domain.ContractRepository;
import io.leasingninja.riskassessment.infrastructure.ContractRepositoryMemImpl;


@Configuration
public class RiskAssessmentConfig {

	@Bean
	public ContractRepository riskassessmentContractRepository() {
		return new ContractRepositoryMemImpl();
	}
	
}
