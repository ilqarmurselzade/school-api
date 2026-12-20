package az.iktex.organization.structure.test_ders.controller;

import az.iktex.organization.structure.test_ders.enums.Gender;
import az.iktex.organization.structure.test_ders.request.PassportRequest;
import az.iktex.organization.structure.test_ders.request.UserRequest;
import az.iktex.organization.structure.test_ders.response.PassportResponse;
import az.iktex.organization.structure.test_ders.response.UserResponse;
import az.iktex.organization.structure.test_ders.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "User", description = "İstifadəçilərin və onların pasportlarının idarə olunması")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(
            summary = "Yeni istifadəçi yarat",
            description = "Yeni istifadəçi yaradır və 201 qaytarır. "
                    + "Validasiya xətasında 400 (ERR-1000); "
                    + "email artıq mövcuddursa 409 (ERR-2601)."
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody UserRequest request) {
        return userService.create(request);
    }

    @Operation(
            summary = "İstifadəçini ID ilə tap",
            description = "Tapılmasa 404 (ERR-2600). ID rəqəm deyilsə 400 (ERR-1003)."
    )
    @GetMapping("/{id}")
    public UserResponse getById(@PathVariable Long id) {
        return userService.getById(id);
    }

    @Operation(
            summary = "İstifadəçini email ilə tap",
            description = "Tapılmasa 404 (ERR-2600). email parametri çatışmırsa 400 (ERR-1004)."
    )
    @GetMapping("/by-email")
    public UserResponse getByEmail(@RequestParam String email) {
        return userService.getByEmail(email);
    }

    @Operation(
            summary = "İstifadəçiləri siyahıla",
            description = "Bütün istifadəçiləri qaytarır. İstəyə bağlı gender parametri ilə cinsə görə süzgəcdən keçirir. "
                    + "gender dəyəri yanlışdırsa 400 (ERR-1003)."
    )
    @GetMapping
    public List<UserResponse> getAll(@RequestParam(required = false) Gender gender) {
        return userService.getAll(gender);
    }

    @Operation(
            summary = "Pasportu olmayan istifadəçilər",
            description = "Heç bir pasportu olmayan istifadəçiləri qaytarır."
    )
    @GetMapping("/without-passport")
    public List<UserResponse> getWithoutPassport() {
        return userService.getWithoutPassport();
    }

    @Operation(
            summary = "İstifadəçini yenilə",
            description = "İstifadəçi tapılmasa 404 (ERR-2600); "
                    + "validasiya xətasında 400 (ERR-1000); "
                    + "email başqa istifadəçi tərəfindən işlədilirsə 409 (ERR-2602)."
    )
    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id,
                               @Valid @RequestBody UserRequest request) {
        return userService.update(id, request);
    }

    @Operation(
            summary = "İstifadəçini sil",
            description = "Uğurlu silmədə 204 qaytarır. Tapılmasa 404 (ERR-2600)."
    )
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        userService.delete(id);
    }

    @Operation(
            summary = "İstifadəçiyə pasport əlavə et",
            description = "Pasport yaradır və 201 qaytarır. "
                    + "İstifadəçi tapılmasa 404 (ERR-2600); "
                    + "istifadəçinin artıq pasportu varsa 409 (ERR-2603); "
                    + "seriya nömrəsi artıq mövcuddursa 409 (ERR-2605); "
                    + "validasiya xətasında 400 (ERR-1000)."
    )
    @PostMapping("/{id}/passport")
    @ResponseStatus(HttpStatus.CREATED)
    public PassportResponse addPassport(@PathVariable Long id,
                                        @Valid @RequestBody PassportRequest request) {
        return userService.addPassport(id, request);
    }

    @Operation(
            summary = "İstifadəçinin pasportunu gətir",
            description = "İstifadəçi tapılmasa 404 (ERR-2600); pasport yoxdursa 404 (ERR-2604)."
    )
    @GetMapping("/{id}/passport")
    public PassportResponse getPassport(@PathVariable Long id) {
        return userService.getPassport(id);
    }

    @Operation(
            summary = "İstifadəçinin pasportunu sil",
            description = "Uğurlu silmədə 204 qaytarır. "
                    + "İstifadəçi tapılmasa 404 (ERR-2600); pasport yoxdursa 404 (ERR-2604)."
    )
    @DeleteMapping("/{id}/passport")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePassport(@PathVariable Long id) {
        userService.deletePassport(id);
    }
}