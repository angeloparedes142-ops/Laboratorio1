package pe.edu.utp.techlabweb;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class TechlabWebApplicationTests {

    @Autowired
    private Flyway flyway;

    @Test
    void contextLoadsAndAppliesMigrationsV1ToV4() {
        List<String> versions = Arrays.stream(flyway.info().applied())
                .map(MigrationInfo::getVersion)
                .filter(v -> v != null)
                .map(Object::toString)
                .toList();
        assertThat(versions).contains("1", "2", "3", "4");
    }
}
