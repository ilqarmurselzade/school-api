package az.iktex.organization.structure.test_ders;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class TestDersApplication {

	public static void main(String[] args) {
		SpringApplication.run(TestDersApplication.class, args);
	}

}