package com.example.paymentservice.service;

import com.example.paymentservice.client.OrderClient;
import com.example.paymentservice.dto.OrderResponse;
import com.example.paymentservice.dto.PaymentCompletedEvent;
import com.example.paymentservice.dto.PaymentRequest;
import com.example.paymentservice.dto.PaymentResponse;
import com.example.paymentservice.dto.PaymentUpdateRequest;
import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.exception.ResourceNotFoundException;
import com.example.paymentservice.messaging.PaymentEventProducer;
import com.example.paymentservice.repository.PaymentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PaymentService {

    private final PaymentRepository repository;
    private final OrderClient orderClient;
    private final PaymentEventProducer paymentEventProducer;

    public PaymentService(
            PaymentRepository repository,
            OrderClient orderClient,
            PaymentEventProducer paymentEventProducer) {
        this.repository = repository;
        this.orderClient = orderClient;
        this.paymentEventProducer = paymentEventProducer;
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getAmount(),
                payment.getMethod(),
                payment.getStatus(),
                payment.getCreatedAt()
        );
    }

    private Payment findEntityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giao dịch thanh toán: " + id));
    }

    public List<PaymentResponse> getAll(String status) {
        List<Payment> list = (status != null && !status.isBlank())
                ? repository.findByStatusIgnoreCase(status.trim())
                : repository.findAll();
        return list.stream().map(this::toResponse).toList();
    }

    public PaymentResponse getById(Long id) {
        return toResponse(findEntityById(id));
    }

    public List<PaymentResponse> getByOrderId(Long orderId) {
        return repository.findByOrderId(orderId).stream()
                .map(this::toResponse)
                .toList();
    }

    public PaymentResponse create(PaymentRequest request) {
        // Giao tiếp đồng bộ RestClient kiểm tra đơn hàng tại Order Service
        OrderResponse order = orderClient.getById(request.orderId());
        if (order == null) {
            throw new ResourceNotFoundException("Không tìm thấy đơn hàng: " + request.orderId());
        }
        if ("CANCELLED".equalsIgnoreCase(order.status())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Không thể thanh toán đơn hàng đã bị hủy");
        }
        if (repository.existsByOrderIdAndStatus(request.orderId(), "PAID")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Đơn hàng #" + request.orderId() + " đã được thanh toán");
        }

        BigDecimal amountToPay = request.amount() != null ? request.amount() : order.totalAmount();
        if (amountToPay == null || amountToPay.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Số tiền thanh toán phải lớn hơn 0");
        }

        Payment payment = new Payment();
        payment.setOrderId(order.id());
        payment.setAmount(amountToPay);
        payment.setMethod(request.method());
        payment.setStatus("PAID");
        payment.setCreatedAt(LocalDateTime.now());
        Payment saved = repository.save(payment);

        // Giao tiếp bất đồng bộ RabbitMQ thông báo cho Order Service cập nhật trạng thái đơn hàng
        paymentEventProducer.sendPaymentCompleted(new PaymentCompletedEvent(
                saved.getId(),
                saved.getOrderId(),
                saved.getAmount(),
                saved.getMethod()
        ));

        return toResponse(saved);
    }

    public PaymentResponse updateStatus(Long id, PaymentUpdateRequest request) {
        Payment payment = findEntityById(id);
        payment.setStatus(request.status());
        return toResponse(repository.save(payment));
    }

    public void delete(Long id) {
        Payment payment = findEntityById(id);
        if ("PAID".equalsIgnoreCase(payment.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Không thể xóa giao dịch đã thanh toán");
        }
        repository.delete(payment);
    }
}
