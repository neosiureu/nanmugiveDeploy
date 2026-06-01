package edu.kh.semi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

@SpringBootApplication(exclude={SecurityAutoConfiguration.class}) // Spring Security?? ?? ???? ??? ???? ?? ????!
public class SemiProjectBootApplication {

	public static void main(String[] args) {
		SpringApplication.run(SemiProjectBootApplication.class, args);
	}

}