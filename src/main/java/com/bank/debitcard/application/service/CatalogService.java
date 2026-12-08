package com.bank.debitcard.application.service;

import com.bank.debitcard.domain.DebitCardStatus;
import java.util.Arrays;
import java.util.List;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class CatalogService {

	@Cacheable("debit-card-statuses")
	public List<String> statuses() {
		return Arrays.stream(DebitCardStatus.values()).map(Enum::name).toList();
	}
}
