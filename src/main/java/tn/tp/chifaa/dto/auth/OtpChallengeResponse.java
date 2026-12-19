package tn.tp.chifaa.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class OtpChallengeResponse {
    private String challengeId;
    private String status;
}
