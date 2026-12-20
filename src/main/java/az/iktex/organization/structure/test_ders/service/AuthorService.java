package az.iktex.organization.structure.test_ders.service;

import az.iktex.organization.structure.test_ders.entity.Author;
import az.iktex.organization.structure.test_ders.enums.ErrorCode;
import az.iktex.organization.structure.test_ders.exception.AlreadyExistsException;
import az.iktex.organization.structure.test_ders.exception.NotFoundException;
import az.iktex.organization.structure.test_ders.mapper.AuthorMapper;
import az.iktex.organization.structure.test_ders.mapper.BookMapper;
import az.iktex.organization.structure.test_ders.repository.AuthorRepository;
import az.iktex.organization.structure.test_ders.repository.BookRepository;
import az.iktex.organization.structure.test_ders.request.AuthorRequest;
import az.iktex.organization.structure.test_ders.response.AuthorResponse;
import az.iktex.organization.structure.test_ders.response.BookResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthorService {

    private final AuthorRepository authorRepository;
    private final BookRepository bookRepository;
    private final AuthorMapper authorMapper;
    private final BookMapper bookMapper;

    @Transactional
    public AuthorResponse create(AuthorRequest request) {
        if (authorRepository.existsByNameAndSurname(request.name(), request.surname())) {
            throw new AlreadyExistsException(ErrorCode.AUTHOR_ALREADY_EXISTS);
        }
        Author author = authorMapper.toEntity(request);
        return authorMapper.toResponse(authorRepository.save(author));
    }

    public AuthorResponse getById(Long id) {
        return authorMapper.toResponse(findAuthor(id));
    }

    public List<AuthorResponse> getAll(String country) {
        List<Author> authors = (country == null || country.isBlank())
                ? authorRepository.findAll()
                : authorRepository.findAllByCountry(country);
        return authorMapper.toResponseList(authors);
    }

    public List<AuthorResponse> getWithoutBooks() {
        return authorMapper.toResponseList(authorRepository.findAllWithoutBooks());
    }

    public List<BookResponse> getBooks(Long authorId) {
        findAuthor(authorId);
        return bookMapper.toResponseList(bookRepository.findAllByAuthorId(authorId));
    }

    @Transactional
    public AuthorResponse update(Long id, AuthorRequest request) {
        Author author = findAuthor(id);
        if (authorRepository.existsByNameAndSurnameAndIdNot(request.name(), request.surname(), id)) {
            throw new AlreadyExistsException(ErrorCode.AUTHOR_ALREADY_EXISTS);
        }
        authorMapper.updateEntity(request, author);
        // save() çağırmırıq: dirty checking
        return authorMapper.toResponse(author);
    }

    @Transactional
    public void delete(Long id) {
        Author author = findAuthor(id);
        // authorBooks-da cascade ALL + orphanRemoval var: yalnız author_book sətirləri silinir.
        // AuthorBook.book-da cascade olmadığı üçün kitablar qalır.
        authorRepository.delete(author);
    }

    private Author findAuthor(Long id) {
        return authorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.AUTHOR_NOT_FOUND, id));
    }
}