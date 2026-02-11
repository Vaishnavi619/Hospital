package com.example.demo.search.service;

import com.example.demo.entity.Medicine;
import com.example.demo.repository.MedicineRepository;
import com.example.demo.repository.MedicineSearchRepository;
import com.example.demo.search.document.MedicineDocument;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MedicineIndexingService {
    private static final Logger logger =
            LoggerFactory.getLogger(MedicineIndexingService.class);

    private final MedicineRepository medicineRepository;
    private final MedicineSearchRepository medicineSearchRepository;

    public MedicineIndexingService(
            MedicineRepository medicineRepository,
            MedicineSearchRepository medicineSearchRepository) {
        this.medicineRepository = medicineRepository;
        this.medicineSearchRepository = medicineSearchRepository;
    }

    /**
     * 🔁 One-time bulk indexing on application startup
     */
    @PostConstruct
    public void indexAllMedicines() {

        List<Medicine> medicines = medicineRepository.findAll();

        if (medicines.isEmpty()) {
            logger.info("No medicines found to index");
            return;
        }

        List<MedicineDocument> docs = medicines.stream()
                .map(this::mapToDocument)
                .toList();


        medicineSearchRepository.saveAll(docs);

        logger.info("Indexed {} medicines into Elasticsearch", docs.size());
    }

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
