package com.spring.boot;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "API de Excursões", version = "v1", description = "API para motoristas gerenciarem suas viagens de excursão."))
@SecurityScheme(
    name = "basicAuth", // Nome de referência para a segurança
    type = SecuritySchemeType.HTTP,
    scheme = "basic" // Define o tipo como HTTP Basic
)
public class BootApplication {

	public static void main(String[] args) {
		SpringApplication.run(BootApplication.class, args);
	}

}