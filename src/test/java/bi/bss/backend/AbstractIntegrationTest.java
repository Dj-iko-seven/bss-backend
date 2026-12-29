package bi.bss.backend;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.concurrent.atomic.AtomicInteger;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@Import(TestRoleInitializer.class)
public abstract class AbstractIntegrationTest {

    private static final AtomicInteger DB_SEQUENCE = new AtomicInteger();

    @DynamicPropertySource
    static void configurerBaseH2Isolee(DynamicPropertyRegistry registry) {
        String url = "jdbc:h2:mem:bss_test_" + DB_SEQUENCE.incrementAndGet()
                + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DATABASE_TO_LOWER=TRUE";
        registry.add("spring.datasource.url", () -> url);
    }
}
