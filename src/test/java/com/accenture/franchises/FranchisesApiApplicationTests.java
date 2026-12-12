package com.accenture.franchises;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.data.mongodb.auto-index-creation=false")
class FranchisesApiApplicationTests {

	@Test
	void contextLoads() {
	}

}
