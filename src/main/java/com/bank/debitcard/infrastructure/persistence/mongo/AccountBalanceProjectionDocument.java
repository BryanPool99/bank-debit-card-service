package com.bank.debitcard.infrastructure.persistence.mongo;

import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Local projection of the latest known account balance.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "account_balance_projection")
public class AccountBalanceProjectionDocument {

	@Id
	private String accountId;

	private String customerId;

	private BigDecimal balance;

	private Instant updatedAt;
}
