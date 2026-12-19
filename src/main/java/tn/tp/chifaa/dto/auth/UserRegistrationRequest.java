package tn.tp.chifaa.dto.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UserRegistrationRequest {

    @NotBlank
    @Size(max = 10)
    private String ageBand;

    @NotBlank
    @Size(min = 5, max = 5)
    private String governorate;

    @NotBlank
    @Size(max = 10)
    private String preferredLanguage;

    @Size(max = 10)
    private String accessChannel;

    @NotNull
    private Boolean ageConfirmed18plus;

    @NotBlank
    @Size(max = 30)
    private String phoneNumber;

    @NotBlank
    private String challengeId;

    @NotBlank
    @Pattern(regexp = "^[0-9]{6}$")
    private String verificationCode;

    @Size(max = 200)
    private String displayName;

    @Valid
    private List<ConsentGrant> consents = List.of();

    @Getter
    @Setter
    public static class ConsentGrant {
        @NotBlank
        private String purpose;

        @NotBlank
        private String version;

        @NotBlank
        private String captureMethod;
    }
}
