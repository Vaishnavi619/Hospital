package com.example.demo.search.controller;

import com.example.demo.search.document.MedicineDocument;
import com.example.demo.search.service.MedicineSearchService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/medicines")
public class MedicineSearchController {

    private final MedicineSearchService medicineSearchService;

    public MedicineSearchController(MedicineSearchService medicineSearchService) {
        this.medicineSearchService = medicineSearchService;
    }

    @GetMapping(value = "/search", produces = "application/json")
    public List<MedicineDocument> search(@RequestParam String keyword) {
        return medicineSearchService.fuzzySearch(keyword);
    }
}

