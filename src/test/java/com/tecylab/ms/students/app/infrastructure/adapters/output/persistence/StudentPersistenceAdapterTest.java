package com.tecylab.ms.students.app.infrastructure.adapters.output.persistence;

import com.tecylab.ms.students.app.domain.models.Student;
import com.tecylab.ms.students.app.infrastructure.adapters.output.persistence.mapper.StudentPersistenceMapper;
import com.tecylab.ms.students.app.infrastructure.adapters.output.persistence.models.StudentEntity;
import com.tecylab.ms.students.app.infrastructure.adapters.output.persistence.repository.StudentJpaRepository;
import com.tecylab.ms.students.app.utils.TestUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentPersistenceAdapterTest {

    @Mock
    private StudentJpaRepository jpaRepository;

    @Mock
    private StudentPersistenceMapper mapper;

    @InjectMocks
    private StudentPersistenceAdapter persistenceAdapter;

    @Test
    void givenExistingStudentId_whenFindById_thenReturnMappedStudent() {
        Student student = TestUtils.buildStudentMock();
        StudentEntity studentEntity = TestUtils.buildStudentEntityMock();

        when(jpaRepository.findById(anyLong()))
                .thenReturn(Optional.of(studentEntity));

        when(mapper.toStudent(any(StudentEntity.class)))
                .thenReturn(student);

        Optional<Student> result = persistenceAdapter.findById(1L);

        assertAll(
                () -> assertNotNull(result),
                () -> assertTrue(result.isPresent())
        );
        // Verify interactions

        verify(jpaRepository, times(1)).findById(anyLong());
        verify(mapper, times(1)).toStudent(any(StudentEntity.class));
    }

    @Test
    void givenNonExistingStudentId_whenFindById_thenReturnEmptyOptional() {

        when(jpaRepository.findById(anyLong()))
                .thenReturn(Optional.empty());

        Optional<Student> result = persistenceAdapter.findById(1L);

        assertAll(
                () ->  assertNotNull(result), // Verifica que el resultado no sea nulo
                () ->  assertFalse(result.isPresent()) // Verifica que el Optional esté vacío
        );

        verify(jpaRepository, times(1)).findById(anyLong());
        verify(mapper, never()).toStudent(any(StudentEntity.class));
    }

    @Test
    void givenExistingListOfIdsStudents_whenFindByIds_thenReturnMappedStudentsList() {

        when(jpaRepository.findAllById(anyCollection()))
                .thenReturn(Collections.singletonList(TestUtils.buildStudentEntityMock()));

        when(mapper.toStudents(anyList()))
                .thenReturn(Collections.singletonList(TestUtils.buildStudentMock()));

        List<Student> result = persistenceAdapter.findByIds(Collections.singletonList(1L));
        assertAll(
                () -> assertNotNull(result),
                () -> assertFalse(result.isEmpty()),
                () -> assertEquals(1, result.size())
        );

        verify(jpaRepository, times(1)).findAllById(anyCollection());
        verify(mapper, times(1)).toStudents(anyList());
    }

    @Test
    void givenStudentsExists_whenFindAll_thenReturnAllStudents(){
        when(jpaRepository.findAll())
                .thenReturn(Collections.singletonList(TestUtils.buildStudentEntityMock()));

        when(mapper.toStudents(anyList()))
                .thenReturn(Collections.singletonList(TestUtils.buildStudentMock()));

        List<Student> students = persistenceAdapter.findAll();

        assertFalse(students.isEmpty());
        assertEquals(1, students.size());
        verify(jpaRepository, times(1)).findAll();
        verify(mapper, times(1)).toStudents(anyList());
    }

    @Test
    void givenExistingEmail_whenExistsByEmail_thenReturnTrue(){

        when(jpaRepository.existsByEmailIgnoreCase(anyString()))
                .thenReturn(Boolean.TRUE);

        boolean exists = persistenceAdapter.existsByEmail("pepito@email.com");

        assertTrue(exists);
        verify(jpaRepository, times(1)).existsByEmailIgnoreCase(TestUtils.buildStudentMock().getEmail());

    }

    @Test
    void givenNewStudent_whenSave_thenReturnSavedStudentEntity(){

        Student student = TestUtils.buildStudentMock();
        StudentEntity studentEntity = TestUtils.buildStudentEntityMock();

        when(mapper.toStudent(any(StudentEntity.class)))
                .thenReturn(student);

        when(mapper.toStudentEntity(any(Student.class)))
                .thenReturn(studentEntity);

        when(jpaRepository.save(any(StudentEntity.class)))
                .thenReturn(studentEntity);

        Student savedStudent = persistenceAdapter.save(student);

        assertNotNull(savedStudent);
        assertEquals(student.getEmail(), savedStudent.getEmail());

        verify(mapper, times(1)).toStudentEntity(any(Student.class));
        verify(jpaRepository, times(1)).save(any(StudentEntity.class));
        verify(mapper, times(1)).toStudent(any(StudentEntity.class));
    }

    @Test
    void givenStudentId_whenDeleteById_thenReturnEliminated(){

        doNothing().when(jpaRepository).deleteById(anyLong()); // Mocking deleteById to do nothing

        persistenceAdapter.deleteById(1L);

        verify(jpaRepository, times(1)).deleteById(anyLong());

    }

}