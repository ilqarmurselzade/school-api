package az.iktex.organization.structure.test_ders.controller;

import az.iktex.organization.structure.test_ders.request.AuthorRequest;
import az.iktex.organization.structure.test_ders.response.AuthorResponse;
import az.iktex.organization.structure.test_ders.response.BookResponse;
import az.iktex.organization.structure.test_ders.service.AuthorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Author", description = "Müəlliflərin idarə olunması və onların kitabları")
@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService authorService;

    @Operation(
            summary = "Yeni müəllif yarat",
            description = "Yeni müəllif yaradır və 201 qaytarır. "
                    + "Validasiya xətasında 400 (ERR-1000); "
                    + "müəllif artıq mövcuddursa 409 (ERR-2401)."
    )
    @PostMapping
    public ResponseEntity<AuthorResponse> create(@Valid @RequestBody AuthorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authorService.create(request));
    }

    @Operation(
            summary = "Müəllifi ID ilə tap",
            description = "Tapılmasa 404 (ERR-2400). ID rəqəm deyilsə 400 (ERR-1003)."
    )
    @GetMapping("/{id}")
    public AuthorResponse getById(@PathVariable Long id) {
        return authorService.getById(id);
    }

    @Operation(
            summary = "Müəllifləri siyahıla",
            description = "Bütün müəllifləri qaytarır. İstəyə bağlı country parametri ilə ölkəyə görə süzgəcdən keçirir."
    )
    @GetMapping
    public List<AuthorResponse> getAll(@RequestParam(required = false) String country) {
        return authorService.getAll(country);
    }

    @Operation(
            summary = "Kitabı olmayan müəllifləri siyahıla",
            description = "Heç bir kitabı olmayan müəllifləri qaytarır."
    )
    @GetMapping("/without-books")
    public List<AuthorResponse> getWithoutBooks() {
        return authorService.getWithoutBooks();
    }

    @Operation(
            summary = "Müəllifin kitablarını gətir",
            description = "Müəllifin bütün kitablarını qaytarır. "
                    + "Müəllif tapılmasa 404 (ERR-2400). ID rəqəm deyilsə 400 (ERR-1003)."
    )
    @GetMapping("/{id}/books")
    public List<BookResponse> getBooks(@PathVariable Long id) {
        return authorService.getBooks(id);
    }

    @Operation(
            summary = "Müəllifi yenilə",
            description = "Müəllif tapılmasa 404 (ERR-2400); "
                    + "validasiya xətasında 400 (ERR-1000); "
                    + "məlumat artıq başqa müəllifdə varsa 409 (ERR-2401)."
    )
    @PutMapping("/{id}")
    public AuthorResponse update(@PathVariable Long id,
                                 @Valid @RequestBody AuthorRequest request) {
        return authorService.update(id, request);
    }

    @Operation(
            summary = "Müəllifi sil",
            description = "Uğurlu silmədə 204 qaytarır. Tapılmasa 404 (ERR-2400)."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        authorService.delete(id);
        return ResponseEntity.noContent().build();
    }
}