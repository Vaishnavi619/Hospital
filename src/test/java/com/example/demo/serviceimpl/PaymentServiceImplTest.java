package com.example.demo.serviceimpl;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import com.example.demo.dto.PaymentDto;
import com.example.demo.entity.Patient;
import com.example.demo.entity.Payment;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.PaymentRepository;
import com.razorpay.Order;
import com.razorpay.OrderClient;
import com.razorpay.RazorpayClient;

import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private RazorpayClient razorpayClient;

    @Mock
    private OrderClient orderClient;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private Patient patient;
    private PaymentDto paymentDto;

    @BeforeEach
    void setUp() {

        // ✅ MANUAL FIELD INJECTION (IMPORTANT)
        razorpayClient.orders = orderClient;

        patient = new Patient();
        patient.setPatientId(1);

        paymentDto = new PaymentDto(500.0, 1);
    }

    // ====================================================
    // createOrder
    // ====================================================

    @Test
    void createOrder_shouldCreateOrderAndSavePayment() throws Exception {

        // Arrange
        JSONObject json = new JSONObject();
        json.put("id", "order_123");

        Order order = new Order(json);

        when(orderClient.create(any(JSONObject.class)))
                .thenReturn(order);

        when(patientRepository.findById(1))
                .thenReturn(Optional.of(patient));

        when(paymentRepository.save(any(Payment.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        // Act
        Order result = paymentService.createOrder(paymentDto);

        // Assert (Sonar safe)
        assertThat(result)
                .isNotNull()
                .extracting(o -> o.get("id"))
                .isEqualTo("order_123");

        verify(paymentRepository, times(1))
                .save(any(Payment.class));
    }

    @Test
    void createOrder_shouldThrowException_whenPatientNotFound() throws Exception {

        // Arrange
        JSONObject json = new JSONObject();
        json.put("id", "order_123");

        Order order = new Order(json);

        when(orderClient.create(any(JSONObject.class)))
                .thenReturn(order);

        when(patientRepository.findById(1))
                .thenReturn(Optional.empty());

        // Act
        Throwable thrown =
                catchThrowable(() ->
                        paymentService.createOrder(paymentDto));

        // Assert
        assertThat(thrown)
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Patient not found");
    }

    // ====================================================
    // savePayment
    // ====================================================

    @Test
    void savePayment_shouldUpdatePaymentSuccessfully() {

        Payment payment = new Payment();
        payment.setRazorpayOrderId("order_123");

        when(paymentRepository.findAll())
                .thenReturn(List.of(payment));

        when(paymentRepository.save(any()))
                .thenAnswer(inv -> inv.getArgument(0));

        // Act
        String result =
                paymentService.savePayment(
                        "pay_111", "order_123", "SUCCESS");

        // Assert
        assertThat(result)
                .isEqualTo("Payment saved successfully!");

        assertThat(payment)
                .satisfies(p -> {
                    assertThat(p.getPaymentId()).isEqualTo("pay_111");
                    assertThat(p.getStatus()).isEqualTo("SUCCESS");
                });
    }

    @Test
    void savePayment_shouldThrowException_whenOrderNotFound() {

        when(paymentRepository.findAll())
                .thenReturn(List.of());

        Throwable thrown =
                catchThrowable(() ->
                        paymentService.savePayment(
                                "pay_1", "order_999", "SUCCESS"));

        assertThat(thrown)
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Order not found");
    }
}
