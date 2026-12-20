package az.iktex.organization.structure.test_ders.service;

import az.iktex.organization.structure.test_ders.entity.Course;
import az.iktex.organization.structure.test_ders.entity.Student;
import az.iktex.organization.structure.test_ders.mapper.StudentMapper;
import az.iktex.organization.structure.test_ders.repository.CourseRepository;
import az.iktex.organization.structure.test_ders.repository.StudentRepository;
import az.iktex.organization.structure.test_ders.request.StudentRequest;
import az.iktex.organization.structure.test_ders.response.StudentResponse;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final StudentMapper studentMapper;

    @Transactional
    public StudentResponse create(StudentRequest request) {
        Student student = studentMapper.toEntity(request);
        return studentMapper.toResponse(studentRepository.save(student));
    }

    public StudentResponse getById(Long id) {
        Student student = studentRepository.findByIdWithCourses(id)
                .orElseThrow(() -> new EntityNotFoundException("Student not found: " + id));
        return studentMapper.toDetailResponse(student);
    }

    public List<StudentResponse> getAll() {
        return studentMapper.toResponseList(studentRepository.findAll());
    }

    public List<StudentResponse> getWithoutCourses() {
        return studentMapper.toResponseList(studentRepository.findAllWithoutCourses());
    }

    @Transactional
    public StudentResponse update(Long id, StudentRequest request) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student not found: " + id));
        studentMapper.updateEntity(request, student);
        // save() çağırmırıq: dirty checking tranzaksiya sonunda özü flush edir
        return studentMapper.toResponse(student);
    }

    @Transactional
    public void delete(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student not found: " + id));
        // Student owner tərəfdir və REMOVE cascade yoxdur:
        // yalnız student_course sətirləri silinir, kurslar qalır
        studentRepository.delete(student);
    }

    @Transactional
    public StudentResponse enroll(Long studentId, Long courseId) {
        Student student = studentRepository.findByIdWithCourses(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found: " + studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Course not found: " + courseId));
        if (studentRepository.existsByIdAndCoursesId(studentId, courseId)) {
            throw new IllegalStateException("Student is already enrolled in this course");
        }
        student.addCourse(course);
        return studentMapper.toDetailResponse(student);
    }

    @Transactional
    public void unenroll(Long studentId, Long courseId) {
        Student student = studentRepository.findByIdWithCourses(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found: " + studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new EntityNotFoundException("Course not found: " + courseId));
        if (!studentRepository.existsByIdAndCoursesId(studentId, courseId)) {
            throw new EntityNotFoundException("Student is not enrolled in this course");
        }
        student.removeCourse(course);
    }
}