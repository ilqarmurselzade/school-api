package az.iktex.organization.structure.test_ders.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "author_book",
        uniqueConstraints = @UniqueConstraint(name = "uk_author_book", columnNames = {"author_id", "book_id"})
)
@Getter
@Setter
@NoArgsConstructor
public class AuthorBook {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Cascade YOXDUR: AuthorBook silinəndə Author və Book silinməməlidir
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ab_author"))
    private Author author;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_ab_book"))
    private Book book;
}