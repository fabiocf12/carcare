package com.fabio.carcare;

import com.fabio.carcare.security.JwtConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(JwtConfig.class)
class CarcareApplicationTests {

	@Test
	void contextLoads() {
	}

}
