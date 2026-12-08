package io.leasingninja.riskassessment.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.refEq;
import static org.mockito.BDDMockito.then;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.leasingninja.riskassessment.domain.Contract;
import io.leasingninja.riskassessment.domain.ContractNumber;
import io.leasingninja.riskassessment.domain.ContractRepository;
import io.leasingninja.riskassessment.domain.SignDate;

@ExtendWith(MockitoExtension.class)
class InboxApplicationServiceTest {

	@Mock
	private ContractRepository contracts;

	@InjectMocks
	private InboxApplicationServiceImpl inboxUnderTest;

	@Test
	void givenAnEmptyInbox_whenConfirmSignedContract_thenContractIsSaved() {
		// Given

		// When
		inboxUnderTest.confirmSignedContract("4711", 2019, 12, 24);

		// Then
		then(contracts).should().save(refEq(new Contract(
				ContractNumber.of("4711"),
				SignDate.of(2019, 12, 24))));
	}

}
