package ait.cohort70.student.service;

import ait.cohort70.student.dao.StudentRepository;
import ait.cohort70.student.dto.ScoreDto;
import ait.cohort70.student.dto.StudentCredentialsDto;
import ait.cohort70.student.dto.StudentDto;
import ait.cohort70.student.dto.StudentUpdateDto;
import ait.cohort70.student.dto.exceptions.EntityExistsException;
import ait.cohort70.student.dto.exceptions.NotFoundException;
import ait.cohort70.student.model.Student;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {
    private final StudentRepository studentRepository;
    private final ModelMapper modelMapper;

    @Override
    public void addStudent(StudentCredentialsDto studentCredentialsDto) {
        if (studentRepository.findById(studentCredentialsDto.getId()).isEmpty()) {
            Student student = modelMapper.map(studentCredentialsDto, Student.class);
            studentRepository.save(student);
        } else {
            throw new EntityExistsException();
        }
    }

    @Override
    public StudentDto findStudent(Long id) {
        return studentRepository.findById(id)
                .map(s -> modelMapper.map(s, StudentDto.class))
                .orElseThrow(NotFoundException::new);
    }

    @Override
    public StudentDto removeStudent(Long id) {
        Student removed = studentRepository.findById(id).orElseThrow(NotFoundException::new);
        studentRepository.deleteById(id);
        return modelMapper.map(removed, StudentDto.class);
    }

    @Override
    public StudentCredentialsDto updateStudent(Long id, StudentUpdateDto dto) {
        Student student = studentRepository.findById(id).orElseThrow(NotFoundException::new);
        if (dto.getName() != null) {
            student.setName(dto.getName());
        }
        if (dto.getPassword() != null) {
            student.setPassword(dto.getPassword());
        }
        studentRepository.save(student);
        return modelMapper.map(student, StudentCredentialsDto.class);
    }

    @Override
    public void addScore(Long id, ScoreDto dto) {
        Student student = studentRepository.findById(id).orElseThrow(NotFoundException::new);
        student.addScore(dto.getExamName(), dto.getScore());
        studentRepository.save(student);
    }

    @Override
    public List<StudentDto> findStudentsByName(String name) {
        return studentRepository.findByNameIgnoreCase(name).stream()
                .map(s -> modelMapper.map(s, StudentDto.class))
                .toList();
    }

    @Override
    public Long countStudentsByNames(Set<String> names) {
        return studentRepository.countByNameIn(names);
    }

    @Override
    public List<StudentDto> findStudentsByExamNameMinScore(String examName, Integer minScore) {
        return studentRepository.findByExamAndScoreGreaterThan(examName, minScore)
                .stream()
                .map(s -> modelMapper.map(s, StudentDto.class))
                .toList();
    }
}