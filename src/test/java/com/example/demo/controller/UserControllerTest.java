package com.example.demo.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;

import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import com.example.demo.utility.ResponseStructure;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;


import org.springframework.http.MediaType;

import org.springframework.http.ResponseEntity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    // =================================================
    // ================= SAVE ==========================
    // =================================================

    @Test
    void testSaveUser() throws Exception {

        User user = new User();

        ResponseStructure<User> response = new ResponseStructure<>();
        response.setStatuscode(201);
        response.setMessage("Saved");
        response.setData(user);

        when(userService.saveUser(any(User.class)))
                .thenReturn(ResponseEntity.status(201).body(response));

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user)))
                .andExpect(status().isCreated());
    }

    // =================================================
    // ================= GET BY ID =====================
    // =================================================

    @Test
    void testGetUserById() throws Exception {

        User user = new User();

        ResponseStructure<User> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("Found");
        response.setData(user);

        when(userService.getUserById(1))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk());
    }

    // =================================================
    // ================= GET ALL =======================
    // =================================================

    @Test
    void testGetAllUsers() throws Exception {

        List<User> list = new ArrayList<>();

        ResponseStructure<List<User>> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("All Users");
        response.setData(list);

        when(userService.getAllUsers())
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk());
    }



    // =================================================
    // ================= DELETE ========================
    // =================================================

    @Test
    void testDeleteUser() throws Exception {

        User user = new User();

        ResponseStructure<User> response = new ResponseStructure<>();
        response.setStatuscode(200);
        response.setMessage("Deleted");
        response.setData(user);

        when(userService.deleteUser(1))
                .thenReturn(ResponseEntity.ok(response));

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isOk());
    }

}
