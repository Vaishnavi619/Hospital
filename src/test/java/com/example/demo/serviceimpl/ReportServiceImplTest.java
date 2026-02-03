package com.example.demo.serviceimpl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.BillRepository;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private BillRepository billRepository;

    @InjectMocks
    private ReportServiceImpl reportService;

    // =====================================================
    // getAppointmentsPerMonth
    // =====================================================

    @Test
    void getAppointmentsPerMonth_shouldReturnMonthlyCounts() {

        // Arrange
        List<Object[]> dbResult = List.of(
                new Object[]{"January", 10L},
                new Object[]{"February", 5L}
        );

        when(appointmentRepository.countAppointmentsPerMonth())
                .thenReturn(dbResult);

        // Act
        List<Map<String, Object>> result =
                reportService.getAppointmentsPerMonth();

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(2);

        Map<String, Object> first = result.get(0);

        assertThat(first)
                .containsEntry("month", "January")
                .containsEntry("count", 10L);
    }

    // =====================================================
    // getBillStatusCounts
    // =====================================================

    @Test
    void getBillStatusCounts_shouldReturnStatusCounts() {

        // Arrange
        List<Object[]> dbResult = List.of(
                new Object[]{"PAID", 15L},
                new Object[]{"UNPAID", 3L}
        );

        when(billRepository.countByPaymentStatus())
                .thenReturn(dbResult);

        // Act
        List<Map<String, Object>> result =
                reportService.getBillStatusCounts();

        // Assert
        assertThat(result)
                .isNotNull()
                .hasSize(2);

        Map<String, Object> first = result.get(0);

        assertThat(first)
                .containsEntry("status", "PAID")
                .containsEntry("count", 15L);
    }

    // =====================================================
    // Empty Result Cases
    // =====================================================

    @Test
    void getAppointmentsPerMonth_shouldReturnEmptyList_whenNoData() {

        // Arrange
        when(appointmentRepository.countAppointmentsPerMonth())
                .thenReturn(List.of());

        // Act
        List<Map<String, Object>> result =
                reportService.getAppointmentsPerMonth();

        // Assert
        assertThat(result)
                .isNotNull()
                .isEmpty();
    }

    @Test
    void getBillStatusCounts_shouldReturnEmptyList_whenNoData() {

        // Arrange
        when(billRepository.countByPaymentStatus())
                .thenReturn(List.of());

        // Act
        List<Map<String, Object>> result =
                reportService.getBillStatusCounts();

        // Assert
        assertThat(result)
                .isNotNull()
                .isEmpty();
    }
}
