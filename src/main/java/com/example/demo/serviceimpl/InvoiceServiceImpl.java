package com.example.demo.serviceimpl;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Service;

import com.example.demo.dto.MedicineLineDto;
import com.example.demo.entity.Bill;
import com.example.demo.entity.Doctor;
import com.example.demo.entity.Patient;
import com.example.demo.entity.Prescription;
import com.example.demo.repository.BillRepository;
import com.example.demo.service.InvoiceService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;

@Service
public class InvoiceServiceImpl implements InvoiceService {

    private static final String HOSPITAL_NAME = "CityCare Hospital";
    private static final String TAGLINE = "Excellence in Healthcare";
    private static final String FOOTER_TEXT = "CityCare Hospital • 123 Health Ave, OMR, Chennai - 900096 • Contact: +1-800-CITYCARE";
    private static final String CURRENCY_FORMAT = "₹ %.2f";

    // Theme Colors
    private static final BaseColor PRIMARY = new BaseColor(44, 62, 80);
    private static final BaseColor ACCENT = new BaseColor(52, 152, 219);
    private static final BaseColor BG_LIGHT = new BaseColor(248, 249, 250);
    private static final BaseColor BORDER = new BaseColor(230, 233, 237);

    private final BillRepository billRepository;
    private final ObjectMapper objectMapper;

    public InvoiceServiceImpl(BillRepository billRepository, ObjectMapper objectMapper) {
        this.billRepository = billRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    public ByteArrayInputStream generateInvoice(int billId) {
        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new IllegalArgumentException("Bill not found: " + billId));

        Patient patient = bill.getPatient();
        Prescription prescription = bill.getPrescription();
        Doctor doctor = prescription.getAppointment().getDoctor();

        Document document = new Document(PageSize.A4, 40, 40, 40, 40);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // 1. Modern Header
            addHeader(document, billId, prescription.getDate().toString());

            // 2. Information Cards
            addInfoCards(document, patient, doctor);

            // 3. Medicines Section (Simplified for Medication & Dosage)
            addMedicinesTable(document, prescription.getMedicinesJson());

            // 4. Financial Summary
            addFinancials(document, bill);

            // 5. Professional Footer
            addFooter(document);

            document.close();
        } catch (DocumentException e) {
            throw new IllegalStateException("Invoice generation failed for Bill ID: " + billId, e);
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    private void addHeader(Document document, int billId, String date) throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{2, 1});

        PdfPCell brand = new PdfPCell();
        brand.setBorder(Rectangle.NO_BORDER);
        brand.addElement(new Phrase(HOSPITAL_NAME, new Font(Font.FontFamily.HELVETICA, 22, Font.BOLD, PRIMARY)));
        brand.addElement(new Phrase("\n" + TAGLINE, new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.GRAY)));
        table.addCell(brand);

        PdfPCell meta = new PdfPCell();
        meta.setBorder(Rectangle.NO_BORDER);
        meta.setHorizontalAlignment(Element.ALIGN_RIGHT);
        Paragraph p = new Paragraph("INVOICE", new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, ACCENT));
        p.setAlignment(Element.ALIGN_RIGHT);
        meta.addElement(p);
        Paragraph d = new Paragraph("ID: #INV-" + billId + "\nDate: " + date, new Font(Font.FontFamily.HELVETICA, 10));
        d.setAlignment(Element.ALIGN_RIGHT);
        meta.addElement(d);
        table.addCell(meta);

        document.add(table);
        document.add(new Paragraph("\n"));
    }

    private void addInfoCards(Document document, Patient patient, Doctor doctor) throws DocumentException {
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setSpacingBefore(10);

        table.addCell(createInfoCell("BILL TO", patient.getFullName(), "Age: " + patient.getAge(), "Phone: " + patient.getPhone()));
        table.addCell(createInfoCell("ATTENDING DOCTOR", "Dr. " + doctor.getDoctorName(), doctor.getSpecialization(), "Hospital Staff"));

        document.add(table);
        document.add(new Paragraph("\n"));
    }

    private PdfPCell createInfoCell(String label, String main, String s1, String s2) {
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(10);
        cell.setBackgroundColor(BG_LIGHT);
        cell.addElement(new Phrase(label, new Font(Font.FontFamily.HELVETICA, 9, Font.BOLD, ACCENT)));
        cell.addElement(new Phrase("\n" + main, new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, PRIMARY)));
        cell.addElement(new Phrase("\n" + s1, new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.DARK_GRAY)));
        if (!s2.isBlank()) {
            cell.addElement(new Phrase("\n" + s2, new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, BaseColor.DARK_GRAY)));
        }
        return cell;
    }

    private void addMedicinesTable(Document document, String json) throws DocumentException {
        document.add(new Paragraph("Prescribed Medications", new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, PRIMARY)));
        document.add(new Paragraph("\n"));

        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(100);
        table.setWidths(new float[]{3, 1});

        table.addCell(createHeader("MEDICATION"));
        table.addCell(createHeader("DOSAGE"));

        List<MedicineLineDto> medicines = parseJson(json);
        if (medicines.isEmpty()) {
            PdfPCell empty = new PdfPCell(new Phrase("No medicines recorded", new Font(Font.FontFamily.HELVETICA, 10, Font.ITALIC)));
            empty.setColspan(2);
            empty.setPadding(10);
            table.addCell(empty);
        } else {
            for (MedicineLineDto m : medicines) {
                // Ensure medicineName and dosage are mapped correctly from the DTO
                table.addCell(createData(m.getMedicineName()));
                table.addCell(createData(m.getDosage()));
            }
        }
        document.add(table);
    }

    private void addFinancials(Document document, Bill bill) throws DocumentException {
        document.add(new Paragraph("\n"));
        PdfPTable table = new PdfPTable(2);
        table.setWidthPercentage(45);
        table.setHorizontalAlignment(Element.ALIGN_RIGHT);

        table.addCell(createSummaryLabel("Consultation Fee"));
        table.addCell(createSummaryValue(String.format(CURRENCY_FORMAT, bill.getConsultationFee())));

        table.addCell(createSummaryLabel("Pharmacy Charges"));
        table.addCell(createSummaryValue(String.format(CURRENCY_FORMAT, bill.getMedicineCharges())));

        PdfPCell totalLbl = new PdfPCell(new Phrase("TOTAL AMOUNT", new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, BaseColor.WHITE)));
        totalLbl.setBackgroundColor(PRIMARY);
        totalLbl.setPadding(8);
        totalLbl.setBorder(Rectangle.NO_BORDER);
        table.addCell(totalLbl);

        PdfPCell totalVal = new PdfPCell(new Phrase(String.format(CURRENCY_FORMAT, bill.getTotalAmount()), new Font(Font.FontFamily.HELVETICA, 11, Font.BOLD, BaseColor.WHITE)));
        totalVal.setBackgroundColor(PRIMARY);
        totalVal.setHorizontalAlignment(Element.ALIGN_RIGHT);
        totalVal.setPadding(8);
        totalVal.setBorder(Rectangle.NO_BORDER);
        table.addCell(totalVal);

        document.add(table);
    }

    private void addFooter(Document document) throws DocumentException {
        document.add(new Paragraph("\n\n\n"));
        LineSeparator ls = new LineSeparator();
        ls.setLineColor(BORDER);
        document.add(new Chunk(ls));
        Paragraph f = new Paragraph(FOOTER_TEXT, new Font(Font.FontFamily.HELVETICA, 8, Font.NORMAL, BaseColor.GRAY));
        f.setAlignment(Element.ALIGN_CENTER);
        document.add(f);
    }

    private PdfPCell createHeader(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, ACCENT)));
        c.setBorder(Rectangle.BOTTOM);
        c.setBorderWidth(1.5f);
        c.setBorderColor(ACCENT);
        c.setPaddingBottom(5);
        return c;
    }

    private PdfPCell createData(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, new Font(Font.FontFamily.HELVETICA, 10)));
        c.setBorder(Rectangle.BOTTOM);
        c.setBorderColor(BORDER);
        c.setPadding(8);
        return c;
    }

    private PdfPCell createSummaryLabel(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, BaseColor.GRAY)));
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(5);
        return c;
    }

    private PdfPCell createSummaryValue(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text, new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, PRIMARY)));
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(5);
        return c;
    }

    private List<MedicineLineDto> parseJson(String json) {
        if (json == null || json.isBlank()) return Collections.emptyList();
        try {
            return objectMapper.readValue(json, new TypeReference<List<MedicineLineDto>>() {});
        } catch (IOException e) {
            return Collections.emptyList();
        }
    }
}