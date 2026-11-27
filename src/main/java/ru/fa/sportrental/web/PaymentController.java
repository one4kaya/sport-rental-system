package ru.fa.sportrental.web;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.fa.sportrental.domain.Payment;
import ru.fa.sportrental.payment.PaymentService;
import ru.fa.sportrental.service.DomainException;

import java.util.Map;

/**
 * Приём платёжных событий: HTTP-уведомления ЮKassa и локальная тестовая
 * страница оплаты, используемая в демонстрационном режиме.
 */
@Controller
@RequestMapping
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/api/payments/yookassa/notification")
    public ResponseEntity<Void> yookassaNotification(@RequestBody Map<String, Object> event) {
        String type = (String) event.get("event");
        Object object = event.get("object");
        if (!(object instanceof Map<?, ?> paymentObject)) {
            return ResponseEntity.ok().build();
        }
        String providerPaymentId = (String) paymentObject.get("id");
        if (providerPaymentId == null) {
            return ResponseEntity.ok().build();
        }
        try {
            if ("payment.succeeded".equals(type)) {
                paymentService.handleSucceeded(providerPaymentId);
            } else if ("payment.canceled".equals(type)) {
                paymentService.handleCancelled(providerPaymentId);
            }
        } catch (DomainException exception) {
            // Неизвестный платёж не считается ошибкой приёма: подтверждаем получение,
            // чтобы провайдер не повторял уведомление бесконечно.
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/payments/demo-confirm")
    public String demoConfirm(@RequestParam Long bookingId, Authentication authentication,
                              Model model) {
        Payment payment = paymentService.forBooking(bookingId);
        model.addAttribute("payment", payment);
        model.addAttribute("username", authentication.getName());
        return "payments/demo-confirm";
    }

    @PostMapping("/payments/demo-pay")
    public String demoPay(@RequestParam Long bookingId) {
        Payment payment = paymentService.forBooking(bookingId);
        paymentService.handleSucceeded(payment.getProviderPaymentId());
        return "redirect:/bookings?paid=" + bookingId;
    }
}
