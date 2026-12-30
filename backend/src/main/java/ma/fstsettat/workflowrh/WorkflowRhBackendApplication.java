package ma.fstsettat.workflowrh;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WorkflowRhBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(WorkflowRhBackendApplication.class, args);
	}

}
