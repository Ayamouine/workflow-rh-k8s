package ma.fstsettat.workflowrh.service;

import java.util.List;
import ma.fstsettat.workflowrh.dto.common.PageResponseDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.dto.user.UpdateUserDTO;
import ma.fstsettat.workflowrh.dto.user.UserResponseDTO;

public interface UserService {

    UserResponseDTO createUser(CreateUserDTO dto);

    List<UserResponseDTO> getAllUsers();

    PageResponseDTO<UserResponseDTO> rechercherUsers(String recherche, String role, int page, int size);

    UserResponseDTO getUserById(Long id);

    /** Retourne l'utilisateur courant (avec son profil) à partir de son e-mail. */
    UserResponseDTO getUserByEmail(String email);

    UserResponseDTO updateUser(Long id, UpdateUserDTO dto);

    void deleteUser(Long id);
}
