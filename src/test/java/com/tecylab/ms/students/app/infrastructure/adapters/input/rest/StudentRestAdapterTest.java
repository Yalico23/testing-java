package com.tecylab.ms.students.app.infrastructure.adapters.input.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecylab.ms.students.app.application.ports.input.StudentInputPort;
import com.tecylab.ms.students.app.domain.models.Student;
import com.tecylab.ms.students.app.infrastructure.adapters.input.rest.mapper.StudentRestMapper;
import com.tecylab.ms.students.app.infrastructure.adapters.input.rest.models.request.StudentCreateRequest;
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

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ActiveProfiles("test") // indica que se usará application-test.properties
@ContextConfiguration(classes = {StudentRestAdapter.class}) // carga solo el contexto del controlador
@WebMvcTest(StudentRestAdapter.class) // indica que es un test para el controlador
class StudentRestAdapterTest {

    // los test para el controlador es necesario un application-test.properties
    // aqui solo se probaran los casos de exito, los de error en la clase GlobalControllerAdviceTest

    @Autowired
    private MockMvc mockMvc;  // objeto para simular peticiones HTTP

    @MockitoBean // crea un mock de la clase indicada y lo inyecta en el contexto de Spring
    private StudentInputPort inputPort; // mock del puerto de entrada

    @MockitoBean
    private StudentRestMapper restMapper;

    private ObjectMapper objectMapper; // para convertir objetos a JSON y viceversa

    private final String baseUrl = "/students";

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

        mockMvc.perform(get(baseUrl.concat("/{id}"), 1L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(studentResponse))) // compara el JSON completo
//                .andExpect(jsonPath("$.id").value(studentResponse.getId()))
//                .andExpect(jsonPath("$.firstname").value(studentResponse.getFirstname()))
//                .andExpect(jsonPath("$.email").value(studentResponse.getEmail()))
                .andDo(print());

        verify(inputPort, times(1)).findById(1L);
        verify(restMapper, times(1)).toStudentResponse(student);
    }

    @Test
    @DisplayName("GET /students/find-by-ids - Given existing list of IDs, when findByIds, then returns list of StudentResponses")
    void givenExistingListOfIds_whenFindByIds_thenReturnsListOfStudentResponses() throws Exception {

        List<Student> students = Collections.singletonList(TestUtils.buildStudentMock());
        List<StudentResponse> responses = Collections.singletonList(TestUtils.buildStudentResponseMock());

        when(inputPort.findByIds(anyList()))
                .thenReturn(students);

        when(restMapper.toStudentResponses(anyList()))
                .thenReturn(responses);

        mockMvc.perform(get(baseUrl.concat("/find-by-ids"))
                .param("ids","1","2","3")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(responses)))
                .andDo(print());

        verify(inputPort, times(1)).findByIds(List.of(1L,2L,3L));
        verify(restMapper, times(1)).toStudentResponses(students);

    }

    @Test
    @DisplayName("GET /students - Given existing students, when findAll, then returns list of StudentResponses")
    void givenExistingStudents_whenFindAll_thenReturnsListOfStudentResponses() throws Exception {

        List<Student> students = Collections.singletonList(TestUtils.buildStudentMock());
        List<StudentResponse> responses = Collections.singletonList(TestUtils.buildStudentResponseMock());

        when(inputPort.findAll())
                .thenReturn(students);

        when(restMapper.toStudentResponses(anyList()))
                .thenReturn(responses);

        mockMvc.perform(get(baseUrl)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(responses)))
                .andDo(print());

        verify(inputPort, times(1)).findAll();
        verify(restMapper,times(1)).toStudentResponses(students);

    }

    @Test
    @DisplayName("POST /students - Given valid create request, when save, then return StudentResponse")
    void givenValidCreateRequest_whenSave_thenReturnStudentResponse() throws Exception {

        StudentCreateRequest request = TestUtils.buildStudentCreateRequest();
        Student student = TestUtils.buildStudentMock();
        StudentResponse response = TestUtils.buildStudentResponseMock();

        when(restMapper.toStudent(any(StudentCreateRequest.class)))
                .thenReturn(student);

        when(inputPort.save(any(Student.class)))
                .thenReturn(student);

        when(restMapper.toStudentResponse(any(Student.class)))
                .thenReturn(response);

        mockMvc.perform(post(baseUrl)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location","/students/1"))
                .andExpect(content().json(objectMapper.writeValueAsString(response)))
                .andDo(print());

        verify(inputPort, times(1)).save(student);
        // El controlador no recibe el objeto Student directamente, sino a través del mapper por ello se usa any()
        verify(restMapper, times(1)).toStudent(any(StudentCreateRequest.class));
        verify(restMapper, times(1)).toStudentResponse(student);

    }

    @Test
    @DisplayName("PUT /students/{id} - Given valid create request and student ID, when update, then return StudentResponse")
    void givenValidCreateRequestAndStudentId_whenUpdate_thenReturnStudentResponse() throws Exception {

        Student student = TestUtils.buildStudentMock();
        StudentCreateRequest request = TestUtils.buildStudentCreateRequest();
        StudentResponse response = TestUtils.buildStudentResponseMock();

        when(inputPort.update(anyLong(), any(Student.class)))
                .thenReturn(student);

        when(restMapper.toStudent(any(StudentCreateRequest.class)))
                .thenReturn(student);

        when(restMapper.toStudentResponse(any(Student.class)))
                .thenReturn(response);

        mockMvc.perform(put(baseUrl.concat("/{id}"),1)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(response)))
                .andExpect(result -> {
                    StudentResponse studentUpdated = objectMapper.readValue(result.getResponse().getContentAsString(), StudentResponse.class);
                    assertEquals("Pepito", studentUpdated.getFirstname());
                    assertThat(studentUpdated.getLastname()).isEqualTo("Lopez");
                })
                .andDo(print());

        verify(inputPort, times(1)).update(1L,student);
        verify(restMapper, times(1)).toStudent(any(StudentCreateRequest.class));
        verify(restMapper, times(1)).toStudentResponse(student);

    }

    @Test
    @DisplayName("DELETE /students/{id} - Given student ID, when deleteById, then returns no content")
    void givenStudentId_whenDeleteById_thenReturnsDeleted() throws Exception {

        doNothing().when(inputPort).deleteById(anyLong());

        mockMvc.perform(delete(baseUrl.concat("/{id}"),1L)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent())
                .andDo(print());

        verify(inputPort, times(1)).deleteById(1L);

    }


}