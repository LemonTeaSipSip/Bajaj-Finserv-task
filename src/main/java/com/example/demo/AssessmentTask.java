package com.example.demo; // Keep your existing package name

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
// ... other imports

import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import java.util.Collections;

@SpringBootApplication
public class AssessmentTask implements CommandLineRunner {

	public static void main(String[] args) {
		SpringApplication.run(AssessmentTask.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		RestTemplate restTemplate = new RestTemplate();


		String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";


		String myName = "Shrey Sharma";
		String myRegNo = "22BCE3520";
		String myEmail = "shrey19sharma@gmail.com";

		System.out.println("1. Sending request for: " + myName);

		UserPayload payload = new UserPayload(myName, myRegNo, myEmail);

		// Send POST request
		ResponseEntity<WebhookResponse> response = restTemplate.postForEntity(generateUrl, payload, WebhookResponse.class);
		WebhookResponse responseBody = response.getBody();

		if (responseBody == null) {
			System.out.println("Error: No response received.");
			return;
		}

		String receivedToken = responseBody.getAccessToken();
		String receivedWebhookUrl = responseBody.getWebhookUrl();

		System.out.println("2. Success! Received Token: " + receivedToken);
		System.out.println("   Received Webhook URL: " + receivedWebhookUrl);


		char lastChar = myRegNo.charAt(myRegNo.length() - 1);
		int lastDigit = Character.getNumericValue(lastChar);

		System.out.println("   Last digit of RegNo is: " + lastDigit);
		if (lastDigit % 2 != 0) {
			System.out.println("   ODD -> Solve Question 1");
			System.out.println("   Link: https://drive.google.com/file/d/1LAPx2to9zmN5NDY0tkMrJRnVXfguNr/view?usp=sharing");
		} else {
			System.out.println("   EVEN -> Solve Question 2");
			System.out.println("   Link: https://drive.google.com/file/d/1b0p5C-6fUrUQglJVaWWAAB3P12IfoBCH/view?usp=sharing");
		}

		String mySqlQuery = "SELECT " +
				"T.DEPARTMENT_NAME, " +
				"AVG(TIMESTAMPDIFF(YEAR, T.DOB, CURDATE())) AS AVERAGE_AGE, " +
				"SUBSTRING_INDEX(GROUP_CONCAT(CONCAT(T.FIRST_NAME, ' ', T.LAST_NAME) SEPARATOR ', '), ', ', 10) AS EMPLOYEE_LIST " +
				"FROM ( " +
				"    SELECT DISTINCT " +
				"        e.EMP_ID, " +
				"        e.FIRST_NAME, " +
				"        e.LAST_NAME, " +
				"        e.DOB, " +
				"        d.DEPARTMENT_ID, " +
				"        d.DEPARTMENT_NAME " +
				"    FROM EMPLOYEE e " +
				"    JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
				"    JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID " +
				"    WHERE p.AMOUNT > 70000 " +
				") AS T " +
				"GROUP BY T.DEPARTMENT_ID, T.DEPARTMENT_NAME " +
				"ORDER BY T.DEPARTMENT_ID DESC";

		System.out.println("3. Submitting SQL Solution...");

		// Prepare Headers with JWT Token
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.set("Authorization", receivedToken); //[cite_start]// [cite: 27]

		SolutionPayload solution = new SolutionPayload(mySqlQuery);
		HttpEntity<SolutionPayload> entity = new HttpEntity<>(solution, headers);


		String submitUrl = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

		try {
			ResponseEntity<String> result = restTemplate.exchange(
					submitUrl,
					HttpMethod.POST,
					entity,
					String.class
			);
			System.out.println("4. Submission Result: " + result.getBody());
		} catch (Exception e) {
			System.out.println("Error during submission: " + e.getMessage());
			e.printStackTrace();
		}
	}
}


class UserPayload {
	private String name;
	private String regNo;
	private String email;

	public UserPayload(String name, String regNo, String email) {
		this.name = name;
		this.regNo = regNo;
		this.email = email;
	}

	// Getters and Setters are required for JSON conversion
	public String getName() { return name; }
	public void setName(String name) { this.name = name; }
	public String getRegNo() { return regNo; }
	public void setRegNo(String regNo) { this.regNo = regNo; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
}

class WebhookResponse {
	private String webhookUrl;
	private String accessToken;

	// Getters and Setters
	public String getWebhookUrl() { return webhookUrl; }
	public void setWebhookUrl(String webhookUrl) { this.webhookUrl = webhookUrl; }
	public String getAccessToken() { return accessToken; }
	public void setAccessToken(String accessToken) { this.accessToken = accessToken; }
}

class SolutionPayload {
	private String finalQuery;

	public SolutionPayload(String finalQuery) {
		this.finalQuery = finalQuery;
	}

	public String getFinalQuery() { return finalQuery; }
	public void setFinalQuery(String finalQuery) { this.finalQuery = finalQuery; }
}