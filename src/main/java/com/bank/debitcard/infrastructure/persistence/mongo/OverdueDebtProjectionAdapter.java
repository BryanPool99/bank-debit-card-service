package com.bank.debitcard.infrastructure.persistence.mongo;

import com.bank.debitcard.application.port.out.OverdueDebtProjectionPort;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * Implements the overdue-debt projection with reactive MongoDB.
 */
@Repository
@RequiredArgsConstructor
public class OverdueDebtProjectionAdapter implements OverdueDebtProjectionPort {

	private final OverdueDebtProjectionMongoRepository repository;

	/**
	 * Adds the credit to the customer projection.
	 *
	 * @param customerId customer identifier
	 * @param creditId overdue credit identifier
	 * @param reason human-readable justification
	 * @return completion signal
	 */
	@Override
	public Completable markOverdue(String customerId, String creditId, String reason) {
		return Completable.fromPublisher(repository.findById(customerId)
				.defaultIfEmpty(newDocument(customerId))
				.flatMap(document -> {
					document.getOverdueCreditIds().add(creditId);
					document.setReason(reason);
					document.setUpdatedAt(Instant.now());
					return repository.save(document);
				})
				.then());
	}

	/**
	 * Removes the credit from the customer projection.
	 *
	 * @param customerId customer identifier
	 * @param creditId cleared credit identifier
	 * @return completion signal
	 */
	@Override
	public Completable clearOverdue(String customerId, String creditId) {
		return Completable.fromPublisher(repository.findById(customerId)
				.flatMap(document -> {
					document.getOverdueCreditIds().remove(creditId);
					document.setReason("Credit debt cleared");
					document.setUpdatedAt(Instant.now());
					return repository.save(document);
				})
				.then());
	}

	/**
	 * Reports whether the customer still has overdue credits.
	 *
	 * @param customerId customer identifier
	 * @return true when at least one credit is overdue
	 */
	@Override
	public Single<Boolean> isOverdue(String customerId) {
		return Single.fromPublisher(repository.findById(customerId)
				.map(document -> !document.getOverdueCreditIds().isEmpty())
				.defaultIfEmpty(false));
	}

	/**
	 * Creates an empty projection document.
	 *
	 * @param customerId customer identifier
	 * @return empty projection
	 */
	private OverdueDebtProjectionDocument newDocument(String customerId) {
		OverdueDebtProjectionDocument document = new OverdueDebtProjectionDocument();
		document.setCustomerId(customerId);
		return document;
	}
}
