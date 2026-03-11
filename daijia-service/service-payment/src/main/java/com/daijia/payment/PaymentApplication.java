package com.daijia.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import com.daijia.driver.api.DriverInfoFeignClient;
import com.daijia.order.api.OrderInfoFeignClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = "com.daijia")
@EnableDiscoveryClient
@EnableFeignClients(clients = {OrderInfoFeignClient.class, DriverInfoFeignClient.class})
public class PaymentApplication {
    public static void main(String[] args) {
        SpringApplication.run(PaymentApplication.class, args);
    }
}
