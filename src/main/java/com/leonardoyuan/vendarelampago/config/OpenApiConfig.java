package com.leonardoyuan.vendarelampago.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

	@Bean
	OpenAPI openApi() {
		return new OpenAPI().info(new Info()
				.title("API Venda Relâmpago")
				.version("v1")
				.description("Compra de produtos com estoque limitado, segura para compras simultâneas: "
						+ "nunca vende mais unidades do que existem."));
	}

}
