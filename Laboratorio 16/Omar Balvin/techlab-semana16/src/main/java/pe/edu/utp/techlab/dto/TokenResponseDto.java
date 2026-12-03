package pe.edu.utp.techlab.dto;

public record TokenResponseDto(
        String access_token,
        String token_type,
        long expires_in
) {
}
