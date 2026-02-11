package com.example.demo.serviceimpl;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.*;

import com.example.demo.dto.CsvResult;
import com.example.demo.repository.MedicineSearchRepository;
import com.example.demo.search.document.MedicineDocument;
import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvValidationException;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dto.MedicineEvent;
import com.example.demo.entity.Medicine;
import com.example.demo.exception.NoDataFoundInDatabaseException;
import com.example.demo.exception.UserNotFoundException;
import com.example.demo.exception.CsvProcessingException;
import com.example.demo.kafka.MedicineProducer;
import com.example.demo.repository.MedicineRepository;
import com.example.demo.service.MedicineService;
import com.example.demo.utility.ResponseStructure;

@Service
public class MedicineServiceImpl implements MedicineService {

    private static final Logger logger =
            LoggerFactory.getLogger(MedicineServiceImpl.class);

    // ✅ FIX for java:S1192
    private static final String MEDICINE_NOT_FOUND_MSG = "Medicine Not Found";

    private final MedicineRepository medicineRepository;
    private final MedicineProducer medicineProducer;
    private final MedicineSearchRepository medicineSearchRepository;
    // ✅ Constructor Injection
    public MedicineServiceImpl(
            MedicineRepository medicineRepository,
            MedicineProducer medicineProducer,MedicineSearchRepository medicineSearchRepository) {
        this.medicineRepository = medicineRepository;
        this.medicineProducer = medicineProducer;
        this.medicineSearchRepository=medicineSearchRepository;
    }

    @Override
    public ResponseEntity<ResponseStructure<Medicine>> saveMedicine(Medicine medicine) {

        // 1️⃣ Save to Database
        Medicine savedMedicine = medicineRepository.save(medicine);

        // 2️⃣ Index into Elasticsearch
        MedicineDocument document = mapToDocument(savedMedicine);
        medicineSearchRepository.save(document);

        // 3️⃣ Prepare response
        ResponseStructure<Medicine> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Medicine Added Successfully");
        response.setData(savedMedicine);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<Medicine>> getMedicineById(int medicineId) {

        Medicine medicine = medicineRepository.findById(medicineId)
                .orElseThrow(() ->
                        new UserNotFoundException(MEDICINE_NOT_FOUND_MSG));

        ResponseStructure<Medicine> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Medicine object found by ID");
        response.setData(medicine);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<List<Medicine>>> getAllMedicine() {

        List<Medicine> medicines = medicineRepository.findAll();
        if (medicines.isEmpty()) {
            throw new NoDataFoundInDatabaseException("No Medicine data Found");
        }

        ResponseStructure<List<Medicine>> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("All Medicine objects found");
        response.setData(medicines);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<Medicine>> deleteMedicineById(int medicineId) {

        Medicine medicine = medicineRepository.findById(medicineId)
                .orElseThrow(() ->
                        new UserNotFoundException(MEDICINE_NOT_FOUND_MSG));

        medicineRepository.delete(medicine);

        ResponseStructure<Medicine> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Medicine object deleted by ID");
        response.setData(medicine);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    public ResponseEntity<ResponseStructure<Medicine>> updateMedicine(
            int medicineId,
            Medicine medicine) {

        Medicine existing = medicineRepository.findById(medicineId)
                .orElseThrow(() ->
                        new UserNotFoundException(MEDICINE_NOT_FOUND_MSG));

        updateIfNotNull(medicine.getName(), existing::setName);
        updateIfPositive(medicine.getPrice(), existing::setPrice);
        existing.setDiscontinued(medicine.isDiscontinued());
        updateIfNotNull(medicine.getManufacturerName(), existing::setManufacturerName);
        updateIfNotNull(medicine.getType(), existing::setType);
        updateIfNotNull(medicine.getPackSizeLabel(), existing::setPackSizeLabel);
        updateIfNotNull(medicine.getShortComposition1(), existing::setShortComposition1);
        updateIfNotNull(medicine.getShortComposition2(), existing::setShortComposition2);

        Medicine updated = medicineRepository.save(existing);

        ResponseStructure<Medicine> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Medicine object updated successfully");
        response.setData(updated);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // =====================================================
    // CSV UPLOAD
    // =====================================================

    @Override
    public ResponseEntity<ResponseStructure<String>> saveMedicinesFromCsv(
            MultipartFile file) {

        int sent = 0;
        int duplicates = 0;
        int skipped = 0;

        try (Reader reader = createReader(file);
             CSVReader csvReader =
                     new CSVReaderBuilder(reader).withSkipLines(1).build()) {

            String[] row;
            int rowNum = 1;

            while ((row = csvReader.readNext()) != null) {
                rowNum++;

                CsvResult result = processCsvRow(row, rowNum);
                sent += result.sent;
                duplicates += result.duplicates;
                skipped += result.skipped;
            }

        } catch (IOException | CsvValidationException ex) {
            throw new CsvProcessingException("CSV processing failed", ex);
        }

        String summary = buildSummary(sent, duplicates, skipped);

        ResponseStructure<String> response = new ResponseStructure<>();
        response.setStatuscode(HttpStatus.OK.value());
        response.setMessage("Bulk medicine upload completed via Kafka.");
        response.setData(summary);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }


    // =====================================================
    // Helper Methods
    // =====================================================

    private CsvResult processCsvRow(String[] data, int rowNum) {

        CsvResult result = new CsvResult();

        if (data.length < 8) {

            // ✅ FIX for java:S2629
            if (logger.isErrorEnabled()) {
                logger.error(
                        "CSV row missing fields (row {}): {} (columns={})",
                        rowNum,
                        Arrays.toString(data),
                        data.length
                );
            }

            result.skipped++;
            return result;
        }

        String name = data[0].trim();

        if (medicineRepository.findByName(name).isPresent()) {
            result.duplicates++;
            return result;
        }

        MedicineEvent event = buildMedicineEvent(data, name);
        medicineProducer.sendMedicine(event);
        result.sent++;

        return result;
    }



    public List<MedicineDocument> search(String keyword) {
        Set<MedicineDocument> result = new HashSet<>();

        result.addAll(medicineSearchRepository.findByNameContaining(keyword));
        result.addAll(medicineSearchRepository.findByManufacturerNameContaining(keyword));
        result.addAll(medicineSearchRepository.findByShortComposition1Containing(keyword));

        return new ArrayList<>(result);
    }



    private MedicineEvent buildMedicineEvent(String[] data, String name) {

        MedicineEvent event = new MedicineEvent();
        event.setName(name);
        event.setPrice(parsePrice(data[1]));
        event.setDiscontinued(Boolean.parseBoolean(data[2].trim()));
        event.setManufacturerName(data[3].trim());
        event.setType(data[4].trim());
        event.setPackSizeLabel(data[5].trim());
        event.setShortComposition1(data[6].trim());
        event.setShortComposition2(data[7].trim());

        return event;
    }

    private double parsePrice(String rawPrice) {
        String cleaned = rawPrice.replaceAll("[^0-9.]", "");
        return cleaned.isEmpty() ? 0.0 : Double.parseDouble(cleaned);
    }

    private Reader createReader(MultipartFile file) throws IOException {
        return new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
    }

    private String buildSummary(int sent, int duplicates, int skipped) {
        StringBuilder sb = new StringBuilder("✅ Upload complete: ")
                .append(sent).append(" medicine(s) sent to Kafka.");
        if (duplicates > 0) {
            sb.append(" ").append(duplicates).append(" duplicate(s) skipped.");
        }
        if (skipped > 0) {
            sb.append(" ").append(skipped).append(" malformed row(s) skipped.");
        }
        return sb.toString();
    }

    private void updateIfNotNull(
            String value,
            java.util.function.Consumer<String> setter) {
        if (value != null) {
            setter.accept(value);
        }
    }

    private void updateIfPositive(
            double value,
            java.util.function.DoubleConsumer setter) {
        if (value > 0) {
            setter.accept(value);
        }
    }

    // =====================================================
    // Helper DTO for loop control
    // =====================================================


    public MedicineDocument mapToDocument(Medicine medicine) {
        MedicineDocument doc = new MedicineDocument();
        doc.setMedicineId(medicine.getMedicineId());
        doc.setName(medicine.getName());
        doc.setPrice(medicine.getPrice());
        doc.setDiscontinued(medicine.isDiscontinued());
        doc.setManufacturerName(medicine.getManufacturerName());
        doc.setType(medicine.getType());
        doc.setPackSizeLabel(medicine.getPackSizeLabel());
        doc.setShortComposition1(medicine.getShortComposition1());
        doc.setShortComposition2(medicine.getShortComposition2());
        return doc;
    }

}
