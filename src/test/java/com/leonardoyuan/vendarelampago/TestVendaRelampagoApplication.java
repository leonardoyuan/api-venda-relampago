package com.leonardoyuan.vendarelampago;

import org.springframework.boot.SpringApplication;

public class TestVendaRelampagoApplication {

	public static void main(String[] args) {
		SpringApplication.from(VendaRelampagoApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
