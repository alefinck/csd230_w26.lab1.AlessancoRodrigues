package csd230.lab1;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(properties = {
		"app.jwt.secret=testSecretKeyForApplicationTestsMustBeAtLeast32Bytes!"
})
@ActiveProfiles("h2")
class ApplicationTests {

	@Test
	void contextLoads() {
	}

}