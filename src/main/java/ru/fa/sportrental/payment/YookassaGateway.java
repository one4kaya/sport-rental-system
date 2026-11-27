package ru.fa.sportrental.payment;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;
import ru.fa.sportrental.service.DomainException;

import java.math.BigDecimal;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Клиент API ЮKassa: создание платежа с перенаправлением на страницу оплаты
 * и частичный либо полный возврат. Аутентификация — Basic Auth по shopId
 * и секретному ключу, идемпотентность — ключом в заголовке.
 * Создаётся только в режиме {@code pay.mode=live}.
 */
public class YookassaGateway implements PaymentGateway {

    private final RestClient restClient;

    public YookassaGateway(RestClient.Builder builder,
                           @Value("${pay.yookassa.shop-id}") String shopId,
                           @Value("${pay.yookassa.secret-key}") String secretKey,
                           @Value("${pay.yookassa.api-base}") String apiBase) {
        String token = Base64.getEncoder()
                .encodeToString((shopId + ":" + secretKey).getBytes());
        this.restClient = builder
                .baseUrl(apiBase)
                .defaultHeader("Authorization", "Basic " + token)
                .build();
    }

    @Override
    @SuppressWarnings("unchecked")
    public CreatedPayment createPayment(BigDecimal amount, String description,
                                        String returnUrl, String idempotenceKey, Long bookingId) {
        Map<String, Object> body = new LinkedHashMap<>();
        Map<String, Object> amountBlock = new LinkedHashMap<>();
        amountBlock.put("value", amount.toPlainString());
        amountBlock.put("currency", "RUB");
        body.put("amount", amountBlock);
        body.put("capture", true);
        body.put("description", description);
        Map<String, Object> confirmation = new LinkedHashMap<>();
        confirmation.put("type", "redirect");
        confirmation.put("return_url", returnUrl);
        body.put("confirmation", confirmation);
        body.put("metadata", Map.of("booking_id", String.valueOf(bookingId)));

        Map<String, Object> response = restClient.post()
                .uri("/payments")
                .header("Idempotence-Key", idempotenceKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(Map.class);

        if (response == null || response.get("id") == null) {
            throw new DomainException("Платёжный шлюз не вернул идентификатор платежа");
        }
        Map<String, Object> confirmationResponse =
                (Map<String, Object>) response.get("confirmation");
        String confirmationUrl = confirmationResponse == null ? null
                : (String) confirmationResponse.get("confirmation_url");
        return new CreatedPayment((String) response.get("id"), confirmationUrl);
    }

    @Override
    public void refund(String providerPaymentId, BigDecimal amount, String idempotenceKey) {
        Map<String, Object> body = new LinkedHashMap<>();
        Map<String, Object> amountBlock = new LinkedHashMap<>();
        amountBlock.put("value", amount.toPlainString());
        amountBlock.put("currency", "RUB");
        body.put("payment_id", providerPaymentId);
        body.put("amount", amountBlock);

        restClient.post()
                .uri("/refunds")
                .header("Idempotence-Key", idempotenceKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();
    }

    String newIdempotenceKey() {
        return UUID.randomUUID().toString();
    }
}
