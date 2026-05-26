package app;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class MiguelGarciaApplicationTests {

	@Test
	void contextLoads() {
		assertDoesNotThrow(() -> Class.forName("app.MiguelGarciaApplication"));
	}

}
