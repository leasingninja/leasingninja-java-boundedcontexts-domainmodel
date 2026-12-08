package io.leasingninja.riskassessment.userinterface;

import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.LoggerFactory;
import org.slf4j.Logger;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import io.leasingninja.riskassessment.application.CheckCreditRating;
import io.leasingninja.riskassessment.application.ListContracts;
import io.leasingninja.riskassessment.application.ReadContract;
import io.leasingninja.riskassessment.application.VoteContract;
import io.leasingninja.riskassessment.domain.ContractNumber;
import io.leasingninja.riskassessment.domain.CreditRating;
import io.leasingninja.riskassessment.domain.VoteResult;

@Controller
public class RiskAssessmentController {
	
    private static Logger logger = LoggerFactory.getLogger(RiskAssessmentController.class);

	private final ListContracts listContracts;
	private final ReadContract readContract;
	private final CheckCreditRating checkCreditRating;
	private final VoteContract voteContract;

	public RiskAssessmentController(ListContracts listContracts, ReadContract readContract, CheckCreditRating checkCreditRating, VoteContract voteContract) {
		this.listContracts = listContracts;
		this.readContract = readContract;
		this.checkCreditRating = checkCreditRating;
		this.voteContract = voteContract;
	}

	@GetMapping("/riskassessment/contracts")
	public String listContracts(Model model)
	{
		List<ContractModel> contractModels = this.listContracts.all().stream()
				.map(ContractModelMapper::modelFrom)
				.collect(Collectors.toUnmodifiableList());
		logger.debug("Contract models: " + contractModels);
		model.addAttribute(
				"contracts",
				contractModels);
		return "riskassessment/contracts";
	}
	
	// Todo: really needed?
	@GetMapping("/riskassessment/contract")
	public String showContract(
			@RequestParam(name="number", required = true) String vertragsnummerString,
			Model model) {
//		if (!Contractnumber.isValid(contractNumber)) {
//		// TODO: 
//		return "Invalid Contract Number: " + contractNumber;
//	}

		var contract = this.readContract.readContract(ContractNumber.of(vertragsnummerString));
		if (contract == null) {
			return "No contract with number " + vertragsnummerString + " in inbox.";
		}
			
		var vertragModel = ContractModelMapper.modelFrom(contract);
		model.addAttribute("contract", vertragModel);
		model.addAttribute("editing_disabled", contract.isVoted());

		return "riskassessment/contract";
	}

	@GetMapping("/riskassessment/rating")
	public String showCreditRating(
			@RequestParam(name="contract_number", required = true) String contractNumberString,
			Model model) {

		var contract = this.readContract.readContract(ContractNumber.of(contractNumberString));
		if (contract == null) {
			return "No contract with number " + contractNumberString + " in inbox.";
		}
			
		var contractModel = ContractModelMapper.modelFrom(contract);
		model.addAttribute("contract", contractModel);
		model.addAttribute("editing_disabled", contract.isVoted());

		return "riskassessment/rating";
	}

	@PostMapping("/riskassessment/rate_contract")
    public String enterCreditRating(
            @RequestParam(name="contract_number") String contractNumber,
            @RequestParam(name="creditRating") Integer creditRatingString,
            Model model) {
		if (contractNumber == null || creditRatingString == null || !CreditRating.isValid(creditRatingString)) {
			return "Invalid parameters: contract number: " + contractNumber + ", credit rating: " + creditRatingString;
		}

		logger.debug("Trying to enter credit rating " + creditRatingString + " for contract " + contractNumber);
		this.checkCreditRating.checkCreditRating(
                ContractNumber.of(contractNumber),
                CreditRating.of(creditRatingString));

		return "redirect:/riskassessment/rating?contract_number=" + contractNumber;
    }

    @PostMapping("/riskassessment/vote")
    public String voteContract(
            @RequestParam(name="contract_number") String contractNumber,
            @RequestParam(name="vote_result") String voteResult,
            Model model) {
//		if (!Contractnumber.isValid(contractNumber)) {
//			// TODO:
//			return "Invalid Contract Number: " + contractNumber;
//		}
        try {
            VoteResult.valueOf(voteResult);
        } catch(IllegalArgumentException e) {
            // TODO:
            return "Invalid vote result: " + voteResult;
        }

        this.voteContract.vote(
                ContractNumber.of(contractNumber),
                VoteResult.valueOf(voteResult));
        return "redirect:/riskassessment/vote?number=" + contractNumber;
    }

}
