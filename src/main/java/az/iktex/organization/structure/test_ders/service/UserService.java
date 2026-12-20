package az.iktex.organization.structure.test_ders.service;

import az.iktex.organization.structure.test_ders.entity.Passport;
import az.iktex.organization.structure.test_ders.entity.User;
import az.iktex.organization.structure.test_ders.enums.ErrorCode;
import az.iktex.organization.structure.test_ders.enums.Gender;
import az.iktex.organization.structure.test_ders.exception.AlreadyExistsException;
import az.iktex.organization.structure.test_ders.exception.NotFoundException;
import az.iktex.organization.structure.test_ders.mapper.PassportMapper;
import az.iktex.organization.structure.test_ders.mapper.UserMapper;
import az.iktex.organization.structure.test_ders.repository.PassportRepository;
import az.iktex.organization.structure.test_ders.repository.UserRepository;
import az.iktex.organization.structure.test_ders.request.PassportRequest;
import az.iktex.organization.structure.test_ders.request.UserRequest;
import az.iktex.organization.structure.test_ders.response.PassportResponse;
import az.iktex.organization.structure.test_ders.response.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true) // default: bütün metodlar yalnız oxuyur
public class UserService {

    private final UserRepository userRepository;
    private final PassportRepository passportRepository;
    private final UserMapper userMapper;
    private final PassportMapper passportMapper;

    // ===== USER =====

    @Transactional
    public UserResponse create(UserRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new AlreadyExistsException(ErrorCode.USER_EMAIL_EXISTS);
        }
        User user = userMapper.toEntity(request);
        return userMapper.toResponse(userRepository.save(user));
    }

    public UserResponse getById(Long id) {
        // JOIN FETCH: user və passport tək SELECT ilə gəlir
        User user = userRepository.findByIdWithPassport(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.USER_NOT_FOUND, id));
        return userMapper.toResponse(user);
    }

    public UserResponse getByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException(ErrorCode.USER_NOT_FOUND, email));
        return userMapper.toResponse(user);
    }

    public List<UserResponse> getAll(Gender gender) {
        List<User> users = (gender == null)
                ? userRepository.findAllWithPassport()
                : userRepository.findAllByGender(gender);
        return userMapper.toResponseList(users);
    }

    public List<UserResponse> getWithoutPassport() {
        return userMapper.toResponseList(userRepository.findAllByPassportIsNull());
    }

    @Transactional
    public UserResponse update(Long id, UserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.USER_NOT_FOUND, id));
        if (userRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new AlreadyExistsException(ErrorCode.USER_EMAIL_USED);
        }
        // save() çağırmırıq: user "managed" olduğu üçün dəyişiklik tranzaksiya sonunda
        // avtomatik bazaya yazılır (dirty checking).
        userMapper.updateEntity(request, user);
        return userMapper.toResponse(user);
    }

    @Transactional
    public void delete(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(ErrorCode.USER_NOT_FOUND, id));
        userRepository.delete(user); // cascade = ALL olduğu üçün passport
    }

    // ===== PASSPORT =====

    @Transactional
    public PassportResponse addPassport(Long userId, PassportRequest request) {
        User user = userRepository.findByIdWithPassport(userId)
                .orElseThrow(() -> new NotFoundException(ErrorCode.USER_NOT_FOUND, userId));

        if (user.getPassport() != null) {
            throw new AlreadyExistsException(ErrorCode.USER_PASSPORT_EXISTS);
        }
        if (passportRepository.existsBySerialNumber(request.serialNumber())) {
            throw new AlreadyExistsException(ErrorCode.PASSPORT_SERIAL_EXISTS);
        }

        Passport passport = passportMapper.toEntity(request);
        user.setPassport(passport); // iki tərəfi sinxron bağlayır
        return passportMapper.toResponse(passportRepository.save(passport));
    }

    public PassportResponse getPassport(Long userId) {
        Passport passport = passportRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException(ErrorCode.PASSPORT_NOT_FOUND, userId));
        return passportMapper.toResponse(passport);
    }

    @Transactional
    public void deletePassport(Long userId) {
        User user = userRepository.findByIdWithPassport(userId)
                .orElseThrow(() -> new NotFoundException(ErrorCode.USER_NOT_FOUND, userId));
        if (user.getPassport() == null) {
            throw new NotFoundException(ErrorCode.PASSPORT_NOT_FOUND, userId);
        }
        // null edəndə orphanRemoval işə düşür və passport bazadan silinir
        user.setPassport(null);
    }
}