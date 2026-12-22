package com.epicode.sportmatch.clients;

import com.epicode.sportmatch.exceptions.BadRequestException;
import com.epicode.sportmatch.exceptions.ExternalServiceException;
import kong.unirest.core.HttpResponse;
import kong.unirest.core.JsonNode;
import kong.unirest.core.UnirestException;
import kong.unirest.core.UnirestInstance;
import kong.unirest.core.json.JSONArray;
import kong.unirest.core.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class GeocodingClient {

	private static final Logger log = LoggerFactory.getLogger(GeocodingClient.class);
	private static final long MIN_INTERVAL_MILLIS = 1100;

	private final UnirestInstance unirest;
	private final String baseUrl;
	private final String userAgent;
	private long lastRequestAt;

	public GeocodingClient(UnirestInstance unirest,
			@Value("${app.nominatim.base-url}") String baseUrl,
			@Value("${app.nominatim.contact-email}") String contactEmail) {
		this.unirest = unirest;
		this.baseUrl = baseUrl;
		this.userAgent = "SportMatch/1.0 (" + contactEmail + ")";
	}

	public synchronized Coordinates geocode(String city, String address) {
		waitForNextRequest();
		JSONArray results = search(city, address);
		if (results.length() == 0) {
			throw new BadRequestException("Address not found: " + address + ", " + city);
		}
		JSONObject result = results.getJSONObject(0);
		return new Coordinates(
				Double.parseDouble(result.getString("lat")),
				Double.parseDouble(result.getString("lon")));
	}

	private JSONArray search(String city, String address) {
		try {
			HttpResponse<JsonNode> response = unirest.get(baseUrl + "/search")
					.header("User-Agent", userAgent)
					.queryString("street", address)
					.queryString("city", city)
					.queryString("format", "jsonv2")
					.queryString("limit", 1)
					.asJson();
			if (response.isSuccess() && response.getBody() != null) {
				return response.getBody().getArray();
			}
			log.error("Nominatim answered with status {}", response.getStatus());
		} catch (UnirestException ex) {
			log.error("Nominatim is not reachable", ex);
		}
		throw new ExternalServiceException("The address service is not available, please try again later");
	}

	private void waitForNextRequest() {
		long wait = lastRequestAt + MIN_INTERVAL_MILLIS - System.currentTimeMillis();
		if (wait > 0) {
			try {
				Thread.sleep(wait);
			} catch (InterruptedException ex) {
				Thread.currentThread().interrupt();
				throw new ExternalServiceException("The address request was interrupted");
			}
		}
		lastRequestAt = System.currentTimeMillis();
	}
}
