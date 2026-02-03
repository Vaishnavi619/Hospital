package com.example.demo.serviceimpl;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import com.example.demo.entity.PatientIndex;
import com.example.demo.repository.PatientSearchRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PatientSearchServiceImplTest {

    @Mock
    private PatientSearchRepository searchRepository;

    @InjectMocks
    private PatientSearchServiceImpl searchService;

    private PatientIndex patient;

    @BeforeEach
    void setUp() {

        patient = new PatientIndex();
        patient.setId("1");
        patient.setFullName("Vaishnavi");
        patient.setPhone(9876543210L);
        patient.setAddress("Bangalore");
    }

    // =====================================================
    // searchByName
    // =====================================================

    @Test
    void searchByName_shouldReturnFuzzyResults_whenAvailable() {

        when(searchRepository.fuzzySearchByFullName("Vai"))
                .thenReturn(List.of(patient));

        List<PatientIndex> result =
                searchService.searchByName("Vai");

        assertThat(result)
                .isNotEmpty()
                .hasSize(1)
                .contains(patient);

        verify(searchRepository, never())
                .findByFullNameContainingIgnoreCase(any());
    }

    @Test
    void searchByName_shouldFallbackToContains_whenFuzzyIsEmpty() {

        when(searchRepository.fuzzySearchByFullName("Vai"))
                .thenReturn(List.of());

        when(searchRepository.findByFullNameContainingIgnoreCase("Vai"))
                .thenReturn(List.of(patient));

        List<PatientIndex> result =
                searchService.searchByName("Vai");

        assertThat(result)
                .isNotEmpty()
                .contains(patient);

        verify(searchRepository)
                .findByFullNameContainingIgnoreCase("Vai");
    }

    @Test
    void searchByName_shouldReturnEmpty_whenNoMatch() {

        when(searchRepository.fuzzySearchByFullName("Xyz"))
                .thenReturn(List.of());

        when(searchRepository.findByFullNameContainingIgnoreCase("Xyz"))
                .thenReturn(List.of());

        List<PatientIndex> result =
                searchService.searchByName("Xyz");

        assertThat(result)
                .isEmpty();
    }

    // =====================================================
    // searchByPhone
    // =====================================================

    @Test
    void searchByPhone_shouldReturnMatchingPatients() {

        when(searchRepository.findByPhoneContaining("9876"))
                .thenReturn(List.of(patient));

        List<PatientIndex> result =
                searchService.searchByPhone("9876");

        assertThat(result)
                .isNotEmpty()
                .contains(patient);
    }

    @Test
    void searchByPhone_shouldReturnEmpty_whenNoMatch() {

        when(searchRepository.findByPhoneContaining("0000"))
                .thenReturn(List.of());

        List<PatientIndex> result =
                searchService.searchByPhone("0000");

        assertThat(result)
                .isEmpty();
    }

    // =====================================================
    // searchByAddress
    // =====================================================

    @Test
    void searchByAddress_shouldReturnMatchingPatients() {

        when(searchRepository.findByAddressContainingIgnoreCase("bang"))
                .thenReturn(List.of(patient));

        List<PatientIndex> result =
                searchService.searchByAddress("bang");

        assertThat(result)
                .isNotEmpty()
                .contains(patient);
    }

    @Test
    void searchByAddress_shouldReturnEmpty_whenNoMatch() {

        when(searchRepository.findByAddressContainingIgnoreCase("delhi"))
                .thenReturn(List.of());

        List<PatientIndex> result =
                searchService.searchByAddress("delhi");

        assertThat(result)
                .isEmpty();
    }
}
