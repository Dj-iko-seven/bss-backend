package bi.bss.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.context.annotation.Import;

@SpringBootTest
@ActiveProfiles("test")
@Import(TestRoleInitializer.class)
class BssBackendApplicationTests {

	@Test
	void contextLoads() {
	}

}
