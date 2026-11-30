package ru.fa.sportrental.payment;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.fa.sportrental.payment.DemoPaymentGateway;
import ru.fa.sportrental.payment.PaymentGateway;
import ru.fa.sportrental.payment.YookassaGateway;

/**
 * Выбор платёжного шлюза: провайдер при заданных ключах, иначе демонстрационный.
 */
@Configuration
public class PaymentGatewayConfig {

    @Bean
    @ConditionalOnProperty(name = "pay.mode", havingValue = "live")
    PaymentGateway yookassaGateway(YookassaGateway gateway) {
        return gateway;
    }

    @Bean
    @ConditionalOnProperty(name = "pay.mode", havingValue = "demo", matchIfMissing = true)
    PaymentGateway demoPaymentGateway() {
        return new DemoPaymentGateway();
    }
}

