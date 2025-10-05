package org.niit.book_tracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.util.Base64;
@SpringBootApplication
public class BookTrackerApplication {

	public static void main(String[] args) {
		SpringApplication.run(BookTrackerApplication.class, args);

//		SecretKey key = Keys.secretKeyFor(SignatureAlgorithm.HS256); // génère une clé de 256 bits
//		String encodedKey = Base64.getEncoder().encodeToString(key.getEncoded());
//		System.out.println("==================JWT Secret: " + encodedKey);
	}

}
