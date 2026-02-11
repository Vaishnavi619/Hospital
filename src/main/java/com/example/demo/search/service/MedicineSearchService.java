package com.example.demo.search.service;

import java.util.List;

import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.data.elasticsearch.core.query.Query;
import org.springframework.stereotype.Service;

import com.example.demo.search.document.MedicineDocument;
@Service
public class MedicineSearchService {

    private final ElasticsearchOperations elasticsearchOperations;

    public MedicineSearchService(ElasticsearchOperations elasticsearchOperations) {
        this.elasticsearchOperations = elasticsearchOperations;
    }

    public List<MedicineDocument> fuzzySearch(String keyword) {

        Query query = NativeQuery.builder()
                .withQuery(q -> q.bool(b -> b
                        .should(s -> s.matchPhrasePrefix(m -> m
                                .field("name")
                                .query(keyword)
                        ))
                        .should(s -> s.matchPhrasePrefix(m -> m
                                .field("manufacturerName")
                                .query(keyword)
                        ))
                        .should(s -> s.matchPhrasePrefix(m -> m
                                .field("shortComposition1")
                                .query(keyword)
                        ))
                ))
                .build();

        SearchHits<MedicineDocument> hits =
                elasticsearchOperations.search(query, MedicineDocument.class);

        return hits.getSearchHits()
                .stream()
                .map(SearchHit::getContent)
                .toList();
    }
}
