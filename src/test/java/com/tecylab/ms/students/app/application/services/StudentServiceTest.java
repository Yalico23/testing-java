package com.tecylab.ms.students.app.application.services;

import com.tecylab.ms.students.app.application.ports.output.ExternalCoursesOutputPort;
import com.tecylab.ms.students.app.application.ports.output.StudentPersistencePort;
import com.tecylab.ms.students.app.utils.TestUtils;
import com.tecylab.ms.students.app.domain.exceptions.StudentEmailAlreadyExistsException;
import com.tecylab.ms.students.app.domain.exceptions.StudentNotFoundException;
import com.tecylab.ms.students.app.domain.models.Student;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class) // Inicializa Mockito en las pruebas
class StudentServiceTest {

    // Sin MockitoExtension, tendríamos que inicializar los mocks manualmente en un método @BeforeEach
    // @Mocks nulls
    // @InjectMocks no inyecta los mocks en la clase bajo prueba

    @Mock // Simula el comportamiento de StudentPersistencePort
    private StudentPersistencePort persistencePort;

    @Mock // Simula el comportamiento de ExternalCoursesOutputPort
    private ExternalCoursesOutputPort coursesOutputPort;

    @InjectMocks // Inyecta los mocks anteriores en esta instancia de StudentService
    private StudentService studentService;

    @Test
    void givenExistingStudentId_whenFindById_thenReturnStudent() {
        // Inicialización de datos de prueba y configuración de mocks

        when(persistencePort.findById(anyLong())) // Cuando se llame a findById con cualquier Long
                // devuelve un Optional con un estudiante simulado
                .thenReturn(Optional.of(TestUtils.buildStudentMock()));


        // Evaluación del metodo bajo prueba
        Student student = studentService.findById(1L);

        // Comprobación o aserciones de los resultados
        assertNotNull(student); // Verifica que el estudiante no sea nulo
        assertEquals(1L, student.getId()); // Verifica que el ID del estudiante sea 1L
        assertEquals("Pepito", student.getFirstname());

        verify(persistencePort, times(1)).findById(1L); // Verifica que findById se haya llamado exactamente una vez con 1L
    }

    @Test
    void givenNonExistingStudentId_whenFindById_thenThrowException() {
        // Configuración del mock para simular que no se encuentra el estudiante
        when(persistencePort.findById(anyLong()))
                .thenReturn(Optional.empty());

        // Evaluación del método bajo prueba y verificación de la excepción lanzada
        assertThrows(
                StudentNotFoundException.class, // Tipo de excepción esperada
                () -> studentService.findById(1L) // Llamada al método bajo prueba
        );
        verify(persistencePort, times(1)).findById(1L); // Verifica que findById se haya llamado exactamente una vez con 1L
    }

    @Test
    void givenValidStudentsIds_whenFindIds_thenReturnStudentsList(){

        List<Long> ids = List.of(1L);

        when(persistencePort.findByIds(anyCollection()))
                .thenReturn(Collections.singletonList(TestUtils.buildStudentMock()));

        List<Student> students = studentService.findByIds(ids);

        assertFalse(students.isEmpty());
        assertEquals(ids.size(), students.size());
        verify(persistencePort, times(1)).findByIds(ids);

    }

    @Test
    void givenStudentsExists_whenFindAll_thenReturnAllStudents(){
        when(persistencePort.findAll())
                .thenReturn(Collections.singletonList(TestUtils.buildStudentMock()));

        List<Student> students = studentService.findAll();

        assertFalse(students.isEmpty());
        assertEquals(1, students.size());
        verify(persistencePort, times(1)).findAll();
    }

    @Test
    void givenNewStudent_whenSave_thenReturnSavedStudent(){
        Student newStudent = TestUtils.buildStudentMock();

        when(persistencePort.existsByEmail(newStudent.getEmail()))
                .thenReturn(false);

        when(persistencePort.save(any(Student.class)))
                .thenReturn(newStudent);

        Student savedStudent = studentService.save(newStudent);

        assertNotNull(savedStudent);
        assertEquals(newStudent.getEmail(), savedStudent.getEmail());

        verify(persistencePort, times(1)).existsByEmail(newStudent.getEmail());
        verify(persistencePort, times(1)).save(newStudent);
    }

    @Test
    void givenNewStudentEmailExists_whenSave_thenThrowException(){

        Student newStudent = TestUtils.buildStudentMock();

        when(persistencePort.existsByEmail(newStudent.getEmail()))
                .thenReturn(Boolean.TRUE);

        assertThrows(StudentEmailAlreadyExistsException.class,
                () -> studentService.save(newStudent));

        verify(persistencePort, times(1)).existsByEmail(newStudent.getEmail()); // Verifica que existsByEmail se llame una vez
        verify(persistencePort, never()).save(any(Student.class)); // Verifica que save nunca se llame

    }

    @Test
    void givenNewdataStudent_whenUpdate_thenReturnUpdatedStudent(){

        Long studentId = 1L;
        Student updatedData = TestUtils.buildStudentMock();

        when(persistencePort.existsByEmail(updatedData.getEmail()))
                .thenReturn(false);

        when(persistencePort.findById(anyLong()))
               .thenReturn(Optional.of(updatedData));

        when(persistencePort.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0)); // Devuelve el mismo objeto que se pasa a save

        Student updatedStudent = studentService.update(studentId, updatedData);

        assertNotNull(updatedStudent);
        assertEquals("Pepito", updatedStudent.getFirstname());

        verify(persistencePort, times(1)).existsByEmail(updatedData.getEmail());
        verify(persistencePort, times(1)).findById(studentId);
        verify(persistencePort, times(1)).save(any(Student.class));
    }

    @Test
    void givenExistingStudentEmail_whenUpdate_thenThrowException(){

        Long studentId = 1L;
        Student updatedData = TestUtils.buildStudentMock();

        when(persistencePort.existsByEmail(updatedData.getEmail()))
                .thenReturn(true);

        assertThrows(StudentEmailAlreadyExistsException.class,
                () -> studentService.update(studentId, updatedData));

        verify(persistencePort, times(1)).existsByEmail(updatedData.getEmail());
        verify(persistencePort, never()).findById(anyLong());
        verify(persistencePort, never()).save(any(Student.class));
    }

    @Test
    void givenExistingStudentId_whenUpdate_thenThrowException(){

        Long studentId = 1L;
        Student updatedData = TestUtils.buildStudentMock();

        when(persistencePort.existsByEmail(updatedData.getEmail()))
                .thenReturn(false);

        when(persistencePort.findById(anyLong()))
                .thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class,
                () -> studentService.update(studentId, updatedData));

        verify(persistencePort, times(1)).existsByEmail(updatedData.getEmail());
        verify(persistencePort, times(1)).findById(studentId);
        verify(persistencePort, never()).save(any(Student.class));
    }

    @Test
    void givenStudentId_whenDeleteById_thenVerifyDeletion(){
        Long studentId = 1L;

        when(persistencePort.findById(anyLong()))
                .thenReturn(Optional.of(TestUtils.buildStudentMock()));

        studentService.deleteById(studentId);

        verify(persistencePort, times(1)).findById(studentId);
        verify(persistencePort, times(1)).deleteById(studentId);
        verify(coursesOutputPort, times(1)).remoStudentFromCollection(studentId);
    }

    @Test
    void givenNonExistingStudentId_whenDeleteById_thenThrowException(){
        Long studentId = 1L;

        when(persistencePort.findById(anyLong()))
                .thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class,
                () -> studentService.deleteById(studentId));

        verify(persistencePort, times(1)).findById(studentId);
        verify(persistencePort, never()).deleteById(anyLong());
        verify(coursesOutputPort, never()).remoStudentFromCollection(anyLong());
    }

}