package com.epicode.sportmatch.clients;

import kong.unirest.core.HttpResponse;
import kong.unirest.core.JsonNode;
import kong.unirest.core.UnirestException;
import kong.unirest.core.UnirestInstance;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class MailgunClient {

	private static final Logger log = LoggerFactory.getLogger(MailgunClient.class);

	private final UnirestInstance unirest;
	private final String url;
	private final String sender;
	private final String apiKey;

	public MailgunClient(UnirestInstance unirest,
			@Value("${app.mailgun.base-url}") String baseUrl,
			@Value("${app.mailgun.domain}") String domain,
			@Value("${app.mailgun.api-key}") String apiKey) {
		this.unirest = unirest;
		this.url = baseUrl + "/v3/" + domain + "/messages";
		this.sender = "SportMatch <postmaster@" + domain + ">";
		this.apiKey = apiKey;
	}

	public void sendEmail(String recipient, String subject, String text) {
		try {
			HttpResponse<JsonNode> response = unirest.post(url)
					.basicAuth("api", apiKey)
					.field("from", sender)
					.field("to", recipient)
					.field("subject", subject)
					.field("text", text)
					.asJson();
			if (response.isSuccess()) {
				log.info("Email sent: {}", subject);
			} else {
				log.error("Email not sent, Mailgun answered {}: {}", response.getStatus(), response.getBody());
			}
		} catch (UnirestException ex) {
			log.error("Email not sent, Mailgun is not reachable", ex);
		}
	}
}
