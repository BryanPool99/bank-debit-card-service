package com.bank.debitcard.infrastructure.rest;

import com.bank.debitcard.application.port.in.DebitCardUseCase;
import com.bank.debitcard.application.service.CatalogService;
import com.bank.debitcard.domain.CardMovement;
import com.bank.debitcard.domain.DebitCard;
import io.reactivex.rxjava3.core.Single;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class DebitCardController {

	private final DebitCardUseCase useCase;
	private final CatalogService catalogService;

	@PostMapping("/debit-cards")
	public Single<ResponseEntity<DebitCardResponse>> create(@RequestBody DebitCardRequest request) {
		return useCase.create(request.customerId(), request.accountId(), request.holderName())
				.map(card -> ResponseEntity.status(HttpStatus.CREATED).body(toCard(card)));
	}

	@GetMapping("/debit-cards/{id}")
	public Single<ResponseEntity<DebitCardResponse>> findById(@PathVariable String id) {
		return useCase.findById(id).map(card -> ResponseEntity.ok(toCard(card)));
	}

	@GetMapping("/debit-cards/customer/{customerId}")
	public Single<ResponseEntity<List<DebitCardResponse>>> findByCustomer(@PathVariable String customerId) {
		return useCase.findByCustomer(customerId)
				.map(this::toCard)
				.toList()
				.map(ResponseEntity::ok);
	}

	@PostMapping("/debit-cards/{id}/purchase")
	public Single<ResponseEntity<CardMovementResponse>> purchase(
			@PathVariable String id, @RequestBody PurchaseRequest request) {
		return useCase.purchase(id, request.amount(), request.merchant())
				.map(movement -> ResponseEntity.ok(toMovement(movement)));
	}

	@GetMapping("/debit-cards/{id}/movements")
	public Single<ResponseEntity<List<CardMovementResponse>>> movements(@PathVariable String id) {
		return useCase.findMovements(id)
				.map(this::toMovement)
				.toList()
				.map(ResponseEntity::ok);
	}

	@PatchMapping("/debit-cards/{id}/block")
	public Single<ResponseEntity<DebitCardResponse>> block(@PathVariable String id) {
		return useCase.block(id).map(card -> ResponseEntity.ok(toCard(card)));
	}

	@GetMapping("/catalogs/statuses")
	public Single<ResponseEntity<List<String>>> statuses() {
		return Single.fromCallable(catalogService::statuses).map(ResponseEntity::ok);
	}

	private DebitCardResponse toCard(DebitCard card) {
		return new DebitCardResponse(card.id(), card.customerId(), card.accountId(),
				card.cardNumber(), card.holderName(), card.status().name());
	}

	private CardMovementResponse toMovement(CardMovement movement) {
		return new CardMovementResponse(movement.id(), movement.cardId(), movement.accountId(),
				movement.customerId(), movement.amount(), movement.merchant(),
				movement.status().name(), movement.rejectionReason(), movement.occurredAt());
	}

	public record DebitCardRequest(String customerId, String accountId, String holderName) {
	}

	public record PurchaseRequest(BigDecimal amount, String merchant) {
	}

	public record DebitCardResponse(
			String id, String customerId, String accountId, String cardNumber,
			String holderName, String status) {
	}

	public record CardMovementResponse(
			String id, String cardId, String accountId, String customerId, BigDecimal amount,
			String merchant, String status, String rejectionReason, Instant occurredAt) {
	}
}
