package com.example.hex.bootstrap;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.example.hex")
public class HexDemoApplication {
  public static void main(String[] args) {
    SpringApplication.run(HexDemoApplication.class, args);
  }
}
