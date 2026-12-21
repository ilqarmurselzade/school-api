package az.iktex.organization.structure.test_ders.response;

public record AuthResponse(
        String tokenType,
        String accessToken,
        long accessExpiresIn,
        String refreshToken,
        long refreshExpiresIn) {

    @Override
    public String toString() {
        return "AuthResponse[tokenType=" + tokenType
                + ", accessToken=***, refreshToken=***]";
    }
}
