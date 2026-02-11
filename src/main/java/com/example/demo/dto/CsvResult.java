package com.example.demo.dto;

import com.example.demo.entity.Medicine;

public class CsvResult {

    public int sent;
    public int duplicates;
    public int skipped;

    // ✅ ADD THIS
    private Medicine savedMedicine;

    // ✅ Getter & Setter
    public Medicine getSavedMedicine() {
        return savedMedicine;
    }

    public void setSavedMedicine(Medicine savedMedicine) {
        this.savedMedicine = savedMedicine;
    }
}
