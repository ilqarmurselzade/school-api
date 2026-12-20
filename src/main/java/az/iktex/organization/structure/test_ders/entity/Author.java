package az.iktex.organization.structure.test_ders.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "authors")
@Getter
@Setter
@NoArgsConstructor
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "surname", nullable = false, length = 50)
    private String surname;

    @Column(name = "country", length = 50)
    private String country;

    // mappedBy: FK AuthorBook.author sütunundadır, əlaqəni o idarə edir.
    // cascade ALL + orphanRemoval: müəllif silinəndə yalnız author_book sətirləri silinir,
    // Book-lara cascade yoxdur (AuthorBook.book-da cascade verilmir), ona görə kitablar qalır.
    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<AuthorBook> authorBooks = new ArrayList<>();
}