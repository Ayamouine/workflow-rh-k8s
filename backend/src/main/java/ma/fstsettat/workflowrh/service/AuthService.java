package ma.fstsettat.workflowrh.service;

import ma.fstsettat.workflowrh.dto.auth.LoginRequestDTO;
import ma.fstsettat.workflowrh.dto.auth.LoginResponseDTO;

public interface AuthService {
    LoginResponseDTO login(LoginRequestDTO request);
}
