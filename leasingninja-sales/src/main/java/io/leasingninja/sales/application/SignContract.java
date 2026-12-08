package io.leasingninja.sales.application;

import static java.util.Objects.requireNonNull;

import io.hschwentner.dddbits.annotation.ApplicationService;
import io.leasingninja.riskassessment.application.InboxApplicationService;
import io.leasingninja.sales.domain.ContractNumber;
import io.leasingninja.sales.domain.Contracts;
import io.leasingninja.sales.domain.SignDate;

@ApplicationService
public class SignContract {

	private final Contracts contracts;
	private final InboxApplicationService riskassessmentInbox;

	public SignContract(Contracts contracts, InboxApplicationService riskassessmentInbox) {
		this.contracts = contracts;
		this.riskassessmentInbox = riskassessmentInbox;
	}

	public void with(ContractNumber number, SignDate signDate) {
		requireNonNull(number);
		requireNonNull(signDate);

		var contract = this.contracts.with(number);

		contract.sign(signDate);

		this.contracts.save(contract);

		riskassessmentInbox.confirmSignedContract(number.number(), signDate.year(), signDate.month(), signDate.day());
	}

}
