package com.leonardoyuan.vendarelampago;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;

@Slf4j
@SpringBootApplication
public class VendaRelampagoApplication {

	public static void main(String[] args) {
		SpringApplication.run(VendaRelampagoApplication.class, args);
	}

	@EventListener(ApplicationReadyEvent.class)
	void mostrarMensagemDeInicio(ApplicationReadyEvent event) {
		Environment env = event.getApplicationContext().getEnvironment();
		String porta = env.getProperty("local.server.port", "8080");
		String url = "http://localhost:" + porta;

		log.info("""

				==========================================================
				   >>> VENDA RELAMPAGO INICIADA COM SUCESSO <<<
				----------------------------------------------------------
				   API:      {}
				   Swagger:  {}/swagger-ui.html
				==========================================================
				""", url, url);
	}

}
