package com.epicode.sportmatch.config;

import kong.unirest.core.Unirest;
import kong.unirest.core.UnirestInstance;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UnirestConfig {

	@Bean
	public UnirestInstance unirest() {
		UnirestInstance unirest = Unirest.spawnInstance();
		unirest.config().connectTimeout(5000).requestTimeout(10000);
		return unirest;
	}
}
