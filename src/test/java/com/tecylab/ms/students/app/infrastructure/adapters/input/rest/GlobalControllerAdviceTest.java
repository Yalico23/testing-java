package com.tecylab.ms.students.app.infrastructure.adapters.input.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecylab.ms.students.app.application.ports.input.StudentInputPort;
import com.tecylab.ms.students.app.domain.exceptions.StudentEmailAlreadyExistsException;
import com.tecylab.ms.students.app.domain.exceptions.StudentNotFoundException;
import com.tecylab.ms.students.app.domain.models.Student;
import com.tecylab.ms.students.app.infrastructure.adapters.input.rest.mapper.StudentRestMapper;
import com.tecylab.ms.students.app.infrastructure.adapters.input.rest.models.request.StudentCreateRequest;
import com.tecylab.ms.students.app.infrastructure.adapters.input.rest.models.response.ErrorResponse;
import com.tecylab.ms.students.app.utils.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static com.tecylab.ms.students.app.infrastructure.adapters.input.rest.models.enums.ErrorType.FUNCTIONAL;
import static com.tecylab.ms.students.app.infrastructure.adapters.input.rest.models.enums.ErrorType.SYSTEM;
import static com.tecylab.ms.students.app.infrastructure.utils.ErrorCatalog.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@ContextConfiguration(classes = {
        GlobalControllerAdvice.class,
        StudentRestAdapter.class
})
@WebMvcTest(GlobalControllerAdvice.class)
class GlobalControllerAdviceTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentInputPort inputPort;

    @MockitoBean
    private StudentRestMapper restMapper;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    private final String baseUrl = "/students";

    @Test
    void whenThrowsStudentNotFoundException_thenReturnsErrorResponseWithNotFoundHttpStatus() throws Exception {
        when(inputPort.findById(anyLong()))
                .thenThrow(new StudentNotFoundException());

        mockMvc.perform(get(baseUrl.concat("/{id}"), 1L)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(result -> {
                    ErrorResponse response = objectMapper.readValue(result.getResponse().getContentAsString(), ErrorResponse.class);
                    assertAll(
                            () -> assertEquals(STUDENT_NOT_FOUND.getCode(), response.getCode()),
                            () -> assertEquals(FUNCTIONAL, response.getType()),
                            () -> assertEquals(STUDENT_NOT_FOUND.getMessage(), response.getMessage()),
                            () -> assertNotNull(response.getTimestamp())
                    );
                })
                .andDo(print());
    }

    @Test
    void whenThrowsMethodArgumentNotValidException_thenReturnErrorResponseWithBadRequestHttpStatus() throws Exception {

        mockMvc.perform(post(baseUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(result -> {
                    ErrorResponse response = objectMapper.readValue(result.getResponse().getContentAsString(), ErrorResponse.class);
                    assertAll(
                            () -> assertEquals(STUDENT_BAD_PARAMETERS.getCode(), response.getCode()),
                            () -> assertEquals(FUNCTIONAL, response.getType()),
                            () -> assertEquals(STUDENT_BAD_PARAMETERS.getMessage(), response.getMessage()),
                            () -> assertNotNull(response.getDetails()),
                            () -> assertNotNull(response.getTimestamp())
                    );
                })
                .andDo(print());
    }

    @Test
    void whenThrowsStudentEmailAlreadyExistsException_thenReturnsErrorResponseWithBadRequestHttpStatus() throws Exception {

        StudentCreateRequest request = TestUtils.buildStudentCreateRequest();
        Student student = TestUtils.buildStudentMock();

        when(restMapper.toStudent(any(StudentCreateRequest.class)))
                .thenReturn(student);

        when(inputPort.save(any(Student.class)))
                .thenThrow(new StudentEmailAlreadyExistsException(request.getEmail()));

        mockMvc.perform(post(baseUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(result -> {
                    ErrorResponse response = objectMapper.readValue(result.getResponse().getContentAsString(), ErrorResponse.class);
                    assertAll(
                            () -> assertEquals(STUDENT_EMAIL_ALREADY_EXISTS.getCode(), response.getCode()),
                            () -> assertEquals(FUNCTIONAL, response.getType()),
                            () -> assertEquals(STUDENT_EMAIL_ALREADY_EXISTS.getMessage(), response.getMessage()),
                            () -> assertNotNull(response.getDetails()),
                            () -> assertNotNull(response.getTimestamp())
                    );
                })
                .andDo(print());

    }

    @Test
    void whenThrowsGenericException_thenReturnInternalServerErrorResponse() throws Exception {
        when(inputPort.findAll())
                .thenThrow(new RuntimeException("Generic error"));

        mockMvc.perform(get(baseUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(result -> {
                    ErrorResponse errorResponse = objectMapper.readValue(
                            result.getResponse().getContentAsString(), ErrorResponse.class);
                    assertThat(errorResponse.getCode()).isEqualTo(INTERNAL_SERVER_ERROR.getCode());
                    assertThat(errorResponse.getType()).isEqualTo(SYSTEM);
                    assertThat(errorResponse.getMessage()).isEqualTo(INTERNAL_SERVER_ERROR.getMessage());
                    assertThat(errorResponse.getDetails().get(0)).isEqualTo("Generic error");
                    assertThat(errorResponse.getTimestamp()).isNotNull();
                })
                .andDo(print());
    }

}