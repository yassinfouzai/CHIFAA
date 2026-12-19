package tn.tp.chifaa.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StaffMfaRequest {

    @NotBlank
    private String challengeToken;

    @NotBlank
    @Pattern(regexp = "^[0-9]{6}$")
    private String code;
}
