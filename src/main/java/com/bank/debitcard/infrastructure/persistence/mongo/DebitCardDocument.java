package com.bank.debitcard.infrastructure.persistence.mongo;

import com.bank.debitcard.domain.CardMovement;
import com.bank.debitcard.domain.DebitCardStatus;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "debit_cards")
public class DebitCardDocument {

	@Id
	private String id;
	private String customerId;
	private String accountId;
	private String cardNumber;
	private String holderName;
	private DebitCardStatus status;
	private List<CardMovement> movements;
}
