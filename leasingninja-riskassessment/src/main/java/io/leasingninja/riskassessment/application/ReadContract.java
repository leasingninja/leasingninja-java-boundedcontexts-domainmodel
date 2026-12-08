package io.leasingninja.riskassessment.application;

import static java.util.Objects.*;

import org.jmolecules.architecture.layered.ApplicationLayer;
import org.jmolecules.ddd.annotation.Service;

import org.springframework.stereotype.Component;

import io.leasingninja.riskassessment.domain.Contract;
import io.leasingninja.riskassessment.domain.ContractNumber;
import io.leasingninja.riskassessment.domain.ContractRepository;

@Component
@ApplicationLayer
@Service
public class ReadContract {

	private final ContractRepository contracts;

	public ReadContract(ContractRepository contracts) {
		requireNonNull(contracts);

		this.contracts = contracts;
	}

	public Contract readContract(ContractNumber number) {
		requireNonNull(number);

		return this.contracts.findById(number);
	}

}
