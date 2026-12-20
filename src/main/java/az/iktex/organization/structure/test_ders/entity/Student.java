package az.iktex.organization.structure.test_ders.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "students")
@Getter
@Setter
@NoArgsConstructor
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "surname", nullable = false, length = 50)
    private String surname;

    @Column(name = "age", nullable = false)
    private Integer age;

    // Student owner tərəfdir: join cədvəlini (student_course) bu tərəf idarə edir.
    // CascadeType.REMOVE verilmir, çünki tələbə silinəndə kurslar silinməməlidir:
    // kurs başqa tələbələrə də aiddir. Yalnız student_course sətirləri silinir.
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @JoinTable(
            name = "student_course",
            joinColumns = @JoinColumn(name = "student_id",
                    foreignKey = @ForeignKey(name = "fk_sc_student")),
            inverseJoinColumns = @JoinColumn(name = "course_id",
                    foreignKey = @ForeignKey(name = "fk_sc_course")),
            uniqueConstraints = @UniqueConstraint(name = "uk_student_course",
                    columnNames = {"student_id", "course_id"})
    )
    private Set<Course> courses = new HashSet<>();

    // Helper metodlar: iki tərəfi sinxron saxlayır
    public void addCourse(Course course) {
        this.courses.add(course);
        course.getStudents().add(this);
    }

    public void removeCourse(Course course) {
        this.courses.remove(course);
        course.getStudents().remove(this);
    }
}