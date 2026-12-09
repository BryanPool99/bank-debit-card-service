package com.bank.debitcard;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.cloud.config.enabled=false",
		"spring.data.mongodb.auto-index-creation=false",
		"spring.kafka.listener.auto-startup=false",
		"eureka.client.enabled=false"
})
class DebitCardServiceApplicationTests {

	@Test
	void contextLoads() {
	}
}
