package com.example.demo.serviceimpl;

import com.example.demo.repository.AppointmentRepository;
import com.example.demo.repository.BillRepository;
import com.example.demo.service.ReportService;

import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ReportServiceImpl implements ReportService {

    private final AppointmentRepository appointmentRepository;
    private final BillRepository billRepository;

    public ReportServiceImpl (
            AppointmentRepository appointmentRepository,
            BillRepository billRepository) {

        this.appointmentRepository = appointmentRepository;
        this.billRepository = billRepository;
    }

    @Override
    public List<Map<String, Object>> getAppointmentsPerMonth() {
        List<Object[]> results = appointmentRepository.countAppointmentsPerMonth();
        List<Map<String, Object>> response = new ArrayList<>();

        for (Object[] row : results) {
            Map<String, Object> map = new HashMap<>();
            map.put("month", row[0]);
            map.put("count", row[1]);
            response.add(map);
        }

        return response;
    }

    @Override
    public List<Map<String, Object>> getBillStatusCounts() {
        List<Object[]> results = billRepository.countByPaymentStatus();
        List<Map<String, Object>> response = new ArrayList<>();

        for (Object[] row : results) {
            Map<String, Object> map = new HashMap<>();
            map.put("status", row[0]);
            map.put("count", row[1]);
            response.add(map);
        }

        return response;
    }
}
