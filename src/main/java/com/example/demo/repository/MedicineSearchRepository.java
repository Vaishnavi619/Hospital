package com.example.demo.repository;


import com.example.demo.search.document.MedicineDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import java.util.List;

public interface MedicineSearchRepository
        extends ElasticsearchRepository<MedicineDocument, Integer> {

    List<MedicineDocument> findByNameContaining(String keyword);

    List<MedicineDocument> findByManufacturerNameContaining(String keyword);

    List<MedicineDocument> findByShortComposition1Containing(String keyword);
}

