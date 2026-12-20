package az.iktex.organization.structure.test_ders.mapper;

import az.iktex.organization.structure.test_ders.entity.AuthorBook;
import az.iktex.organization.structure.test_ders.entity.Book;
import az.iktex.organization.structure.test_ders.request.BookRequest;
import az.iktex.organization.structure.test_ders.response.AuthorResponse;
import az.iktex.organization.structure.test_ders.response.BookResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring", uses = AuthorMapper.class)
public interface BookMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "authorBooks", ignore = true)
    Book toEntity(BookRequest request);

    // müəlliflər olmadan (LAZY kolleksiyaya toxunmur)
    @Mapping(target = "authors", ignore = true)
    BookResponse toResponse(Book book);

    List<BookResponse> toResponseList(List<Book> books);

    // yalnız detail sorğuda: authorBooks → authors
    @Named("withAuthors")
    @Mapping(target = "authors", source = "authorBooks", qualifiedByName = "authorBooksToAuthors")
    BookResponse toDetailResponse(Book book);

    @Named("authorBooksToAuthors")
    default List<AuthorResponse> authorBooksToAuthors(List<AuthorBook> authorBooks) {
        return authorBooks.stream()
                .map(ab -> new AuthorResponse(
                        ab.getAuthor().getId(),
                        ab.getAuthor().getName(),
                        ab.getAuthor().getSurname(),
                        ab.getAuthor().getCountry()))
                .toList();
    }

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "authorBooks", ignore = true)
    void updateEntity(BookRequest request, @MappingTarget Book book);
}