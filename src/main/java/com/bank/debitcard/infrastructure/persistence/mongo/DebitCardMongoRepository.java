package com.bank.debitcard.infrastructure.persistence.mongo;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

public interface DebitCardMongoRepository extends ReactiveMongoRepository<DebitCardDocument, String> {

	Flux<DebitCardDocument> findByCustomerId(String customerId);
}
