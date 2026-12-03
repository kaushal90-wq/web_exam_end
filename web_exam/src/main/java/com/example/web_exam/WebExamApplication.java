package com.example.web_exam;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

/**
 * NOTE: DataSourceAutoConfiguration and HibernateJpaAutoConfiguration are temporarily
 * excluded while the studio dashboard runs on mock/placeholder data.
 * Remove the `exclude` attribute once MySQL/JPA repositories and credentials are wired up.
 */
@SpringBootApplication(exclude = {
		DataSourceAutoConfiguration.class,
		HibernateJpaAutoConfiguration.class
})
public class WebExamApplication {

	public static void main(String[] args) {
		SpringApplication.run(WebExamApplication.class, args);
	}

}
