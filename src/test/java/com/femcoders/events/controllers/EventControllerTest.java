package com.femcoders.events.controllers;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.femcoders.events.dtos.EventRequest;
import com.femcoders.events.models.Event;
import com.femcoders.events.repositories.EventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class EventControllerTest {
    @Autowired
    MockMvc mockMvc;

    @Autowired
    EventRepository eventRepository;

    @Autowired
    ObjectMapper objectMapper;

    @BeforeEach
    void setup() {
        eventRepository.deleteAll();

        eventRepository.save(new Event("Event 1", "Description 1", 30.5));
        eventRepository.save(new Event("Event 2", "Description 2", 35.5));
        eventRepository.save(new Event("Event 3", "Description 3", 35.5));
    }

    @Test
    void shouldGetAllEventsSuccessfully() throws Exception {
        mockMvc.perform(get("/events").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].name").value("Event 1"));
    }

    @Test
    void shouldCreateEventSuccessfully() throws Exception {
        EventRequest request = new EventRequest("New Event", "New Description", 51.2);

        String json = objectMapper.writeValueAsString(request);

        mockMvc.perform(post("/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("New Event"));
    }
}
