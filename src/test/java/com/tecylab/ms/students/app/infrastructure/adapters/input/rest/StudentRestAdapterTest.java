package com.tecylab.ms.students.app.infrastructure.adapters.input.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecylab.ms.students.app.application.ports.input.StudentInputPort;
import com.tecylab.ms.students.app.domain.models.Student;
import com.tecylab.ms.students.app.infrastructure.adapters.input.rest.mapper.StudentRestMapper;
import com.tecylab.ms.students.app.infrastructure.adapters.input.rest.models.response.StudentResponse;
import com.tecylab.ms.students.app.utils.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test") // indica que se usará application-test.properties
@ContextConfiguration(classes = {StudentRestAdapter.class}) // carga solo el contexto del controlador
@WebMvcTest(StudentRestAdapter.class) // indica que es un test para el controlador
class StudentRestAdapterTest {

    // los test para el controlador es necesario un application-test.properties
    @Autowired
    private MockMvc mockMvc;  // objeto para simular peticiones HTTP

    @MockitoBean // crea un mock de la clase indicada y lo inyecta en el contexto de Spring
    private StudentInputPort inputPort; // mock del puerto de entrada

    @MockitoBean
    private StudentRestMapper restMapper;

    private ObjectMapper objectMapper; // para convertir objetos a JSON y viceversa

    private final String BASE_URL = "/students";

    @BeforeEach
    void setUp() {
        // configuración previa a cada test si es necesario
        objectMapper = new ObjectMapper();
    }

    @Test
    @DisplayName("GET /students/{id} - Given existing student ID, when findById, then returns StudentResponse")
    void givenExistingStudentId_whenFindById_thenReturnsStudentResponse() throws Exception {

        Student student = TestUtils.buildStudentMock();
        StudentResponse studentResponse = TestUtils.buildStudentResponseMock();

        when(inputPort.findById(anyLong()))
                .thenReturn(student);

        when(restMapper.toStudentResponse(any(Student.class)))
                .thenReturn(studentResponse);

        mockMvc.perform(get(BASE_URL.concat("/{id}"), 1L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(studentResponse))) // compara el JSON completo
//                .andExpect(jsonPath("$.id").value(studentResponse.getId()))
//                .andExpect(jsonPath("$.firstname").value(studentResponse.getFirstname()))
//                .andExpect(jsonPath("$.email").value(studentResponse.getEmail()))
                .andDo(print());
    }


}