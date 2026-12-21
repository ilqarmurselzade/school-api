package az.iktex.organization.structure.test_ders.service;
import org.springframework.stereotype.Service;
@Service
public class TokenBlacklistService {
    public boolean isBlacklisted(String jti) {
        return false; // TODO: Tapşırıq 3-də DB yoxlaması ilə əvəz olunacaq
    }
}