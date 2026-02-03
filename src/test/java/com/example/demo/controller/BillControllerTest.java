package com.example.demo.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;

import com.example.demo.entity.Bill;
import com.example.demo.service.BillService;
import com.example.demo.utility.ResponseStructure;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;


import org.springframework.http.ResponseEntity;

import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@SuppressWarnings("java:S5738")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc(addFilters = false)
class BillControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BillService billService;

    // ================= TEST 1 =================

    @Test
    @WithMockUser(roles = "RECEPTIONIST")
    void testGetBillById() throws Exception {

        Bill bill = new Bill();
        bill.setBillId(1);

        ResponseStructure<Bill> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("Found");
        response.setData(bill);

        when(billService.getBillById(1)) // ✅ No eq()
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/bills/1"))
                .andExpect(status().isOk());
    }


    // ================= TEST 2 =================

    @Test
    @WithMockUser(roles = "RECEPTIONIST")
    void testGetAllBills() throws Exception {

        Bill bill = new Bill();
        bill.setBillId(1);

        List<Bill> bills = new ArrayList<>();
        bills.add(bill); // ✅ Not empty

        ResponseStructure<List<Bill>> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("All Bills");
        response.setData(bills);

        when(billService.getAllBills())
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/bills"))
                .andExpect(status().isOk());
    }

}
