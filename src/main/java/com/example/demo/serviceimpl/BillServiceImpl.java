package com.example.demo.serviceimpl;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import com.example.demo.entity.Medicine;
import com.example.demo.repository.MedicineRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.demo.ennums.PaymentStatus;
import com.example.demo.entity.Bill;
import com.example.demo.entity.Patient;
import com.example.demo.entity.Prescription;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.exception.InvalidJsonException;
import com.example.demo.repository.BillRepository;
import com.example.demo.repository.PatientRepository;
import com.example.demo.repository.PrescriptionRepository;
import com.example.demo.service.BillService;
import com.example.demo.service.PatientService;
import com.example.demo.utility.ResponseStructure;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class BillServiceImpl implements BillService {

    private static final String PRICE_KEY = "price";

    private final BillRepository billRepository;
    private final PatientRepository patientRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final PatientService patientService;
    private final MedicineRepository medicineRepository;
    public BillServiceImpl(BillRepository billRepository,
                           PatientRepository patientRepository,
                           PrescriptionRepository prescriptionRepository,
                           PatientService patientService,MedicineRepository medicineRepository) {

        this.billRepository = billRepository;
        this.patientRepository = patientRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.patientService = patientService;
        this.medicineRepository=medicineRepository;
    }

    // ================= SAVE BILL =================

    @Override
    public ResponseEntity<ResponseStructure<Bill>> saveBill(
            int patientId, int prescriptionId, double consultationFee) {

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new UserNotFoundException("Patient not found"));

        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new UserNotFoundException("Prescription not found"));

        double medicineCharges = calculateMedicineCharges(prescription);

        Bill bill = new Bill();
        bill.setPatient(patient);
        bill.setPrescription(prescription);
        bill.setConsultationFee(consultationFee);
        bill.setMedicineCharges(medicineCharges);
        bill.setTotalAmount(medicineCharges + consultationFee);
        bill.setBillDate(LocalDate.now());
        bill.setPaymentStatus(PaymentStatus.UNPAID);

        Bill savedBill = billRepository.save(bill);

        return buildResponse(
                savedBill,
                "Bill generated successfully",
                HttpStatus.OK
        );
    }

    // ================= GET BILL BY ID =================

    @Override
    public ResponseEntity<ResponseStructure<Bill>> getBillById(int billId) {

        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new UserNotFoundException("BILL_NOT_FOUND_MSG"));

        return buildResponse(
                bill,
                "Bill found successfully",
                HttpStatus.OK
        );
    }


    // ================= GET ALL BILLS =================

    @Override
    public ResponseEntity<ResponseStructure<List<Bill>>> getAllBills() {

        List<Bill> bills = billRepository.findAll();

        return buildResponse(
                bills,
                bills.isEmpty() ? "No bills found" : "Bills retrieved successfully",
                bills.isEmpty() ? HttpStatus.NOT_FOUND : HttpStatus.OK
        );
    }

    // ================= DELETE BILL =================

    @Override
    public ResponseEntity<ResponseStructure<Bill>> deleteBillById(int billId) {

        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new UserNotFoundException("Bill not found"));

        billRepository.delete(bill);

        return buildResponse(
                bill,
                "Bill deleted successfully",
                HttpStatus.OK
        );
    }

    // ================= UPDATE BILL =================

    @Override
    public ResponseEntity<ResponseStructure<Bill>> updateBill(int billId, Bill updatedBillData) {

        Bill existingBill = billRepository.findById(billId)
                .orElseThrow(() -> new UserNotFoundException("Bill not found"));

        existingBill.setConsultationFee(updatedBillData.getConsultationFee());

        double medicineCharges =
                calculateMedicineCharges(existingBill.getPrescription());

        existingBill.setMedicineCharges(medicineCharges);
        existingBill.setTotalAmount(
                medicineCharges + existingBill.getConsultationFee());

        Bill updatedBill = billRepository.save(existingBill);

        return buildResponse(
                updatedBill,
                "Bill updated successfully",
                HttpStatus.OK
        );
    }

    // ================= LOGGED-IN PATIENT BILLS =================

    @Override
    public ResponseEntity<ResponseStructure<List<Bill>>> getBillsForLoggedInPatient() {

        ResponseEntity<ResponseStructure<Patient>> response =
                patientService.getLoggedInPatient();

        ResponseStructure<Patient> body = response.getBody();
        if (body == null || body.getData() == null) {
            throw new UserNotFoundException("Logged-in patient not found");
        }

        Patient patient = body.getData();
        List<Bill> bills = billRepository.findByPatient(patient);

        return buildResponse(
                bills,
                "Bills for logged-in patient",
                HttpStatus.OK
        );
    }


    // ================= PRIVATE HELPERS =================

    private double calculateMedicineCharges(Prescription prescription) {

        if (prescription == null
                || prescription.getMedicinesJson() == null
                || prescription.getMedicinesJson().isBlank()) {
            return 0.0;
        }

        try {
            ObjectMapper mapper = new ObjectMapper();

            List<Map<String, Object>> medicines =
                    mapper.readValue(
                            prescription.getMedicinesJson(),
                            new TypeReference<List<Map<String, Object>>>() {}
                    );

            double total = 0.0;

            for (Map<String, Object> med : medicines) {

                // 🔹 medicineId is mandatory
                if (!med.containsKey("medicineId")) {
                    continue;
                }

                int medicineId = Integer.parseInt(
                        med.get("medicineId").toString()
                );

                // 🔹 quantity MUST come only from "quantity"
                int quantity = 0;
                if (med.containsKey("quantity") && med.get("quantity") != null) {
                    quantity = Integer.parseInt(
                            med.get("quantity").toString()
                    );
                }

                // ❌ No quantity → no billing
                if (quantity <= 0) {
                    continue;
                }

                // 🔹 Fetch actual price from Medicine table
                Medicine medicine = medicineRepository.findById(medicineId)
                        .orElseThrow(() ->
                                new UserNotFoundException(
                                        "Medicine not found with ID: " + medicineId));

                double pricePerUnit = medicine.getPrice();

                // 🔹 price × quantity
                total += pricePerUnit * quantity;
            }

            return total;

        } catch (Exception e) {
            throw new InvalidJsonException(
                    "Invalid medicines JSON for prescription ID: "
                            + prescription.getId(), e);
        }
    }



    private double extractPriceSafely(Map<String, Object> medicine) {
        try {
            Object value = medicine.get(PRICE_KEY);
            return value == null ? 0.0 : Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private <T> ResponseEntity<ResponseStructure<T>> buildResponse(
            T data, String message, HttpStatus status) {

        ResponseStructure<T> response = new ResponseStructure<>();
        response.setStatuscode(status.value());
        response.setMessage(message);
        response.setData(data);

        return new ResponseEntity<>(response, status);
    }

    public double previewMedicineCharges(int prescriptionId) {

        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new UserNotFoundException("Prescription not found"));
        System.out.println("🔍 Medicines JSON = " + prescription.getMedicinesJson());

        return calculateMedicineCharges(prescription);
    }

}
