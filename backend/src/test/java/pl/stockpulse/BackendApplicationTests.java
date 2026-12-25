package pl.stockpulse;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "stock.sync.enabled=false")
class BackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
