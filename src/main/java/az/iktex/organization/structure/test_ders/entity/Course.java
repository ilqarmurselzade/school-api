package az.iktex.organization.structure.test_ders.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "courses")
@Getter
@Setter
@NoArgsConstructor
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, unique = true, length = 100)
    private String title;

    @Column(name = "credit", nullable = false)
    private Integer credit;

    @Column(name = "teacher", nullable = false, length = 50)
    private String teacher;

    // Inverse tərəf: mappedBy ilə əlaqəni Student.courses idarə edir.
    // Bu tərəfdən silmə/əlavə join cədvəlinə yazılmır, ona görə kursu silməzdən əvvəl
    // tələbələrlə əlaqəni əl ilə qırmaq lazımdır.
    @ManyToMany(mappedBy = "courses", fetch = FetchType.LAZY)
    private Set<Student> students = new HashSet<>();
}