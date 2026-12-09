package com.bank.debitcard.infrastructure.persistence.mongo;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Local projection of the overdue credit debt held by one customer.
 */
@Data
@NoArgsConstructor
@Document(collection = "overdue_debt_projection")
public class OverdueDebtProjectionDocument {

	@Id
	private String customerId;

	private Set<String> overdueCreditIds = new HashSet<>();

	private String reason;

	private Instant updatedAt;

	@Version
	private Long version;
}
