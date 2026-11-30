package pe.edu.unamba.refindcampus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class ReFindCampusApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReFindCampusApplication.class, args);
	}

}
