package tn.tp.chifaa.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class StaffAuthResponse {

    private String status;
    private String token;
    private String staffId;
    private String role;
}
