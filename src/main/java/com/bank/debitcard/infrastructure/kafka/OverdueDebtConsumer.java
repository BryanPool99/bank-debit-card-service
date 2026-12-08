package com.bank.debitcard.infrastructure.kafka;

import com.bank.debitcard.application.port.in.DebitCardUseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OverdueDebtConsumer {

	private static final Logger log = LoggerFactory.getLogger(OverdueDebtConsumer.class);
	private final DebitCardUseCase useCase;

	public OverdueDebtConsumer(DebitCardUseCase useCase) {
		this.useCase = useCase;
	}

	@KafkaListener(topics = "${bank.kafka.topics.overdue-debt}")
	public void consume(OverdueDebtEvent event) {
		useCase.findByCustomer(event.customerId())
				.flatMapSingle(card -> useCase.block(card.id()))
				.subscribe(
						card -> log.info("Blocked debit card id={} for overdue credit",
								card.id()),
						error -> log.error("Could not block debit cards for customer {}", event.customerId(), error));
	}
}
