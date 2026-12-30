package ma.fstsettat.workflowrh.service.impl;

import java.util.List;
import java.util.stream.Collectors;
import ma.fstsettat.workflowrh.dto.common.PageResponseDTO;
import ma.fstsettat.workflowrh.dto.user.CreateUserDTO;
import ma.fstsettat.workflowrh.dto.user.UpdateUserDTO;
import ma.fstsettat.workflowrh.dto.user.UserProfileDTO;
import ma.fstsettat.workflowrh.dto.user.UserResponseDTO;
import ma.fstsettat.workflowrh.entity.Role;
import ma.fstsettat.workflowrh.entity.User;
import ma.fstsettat.workflowrh.entity.UserProfile;
import ma.fstsettat.workflowrh.enums.RoleName;
import ma.fstsettat.workflowrh.exception.EmailAlreadyExistsException;
import ma.fstsettat.workflowrh.exception.ResourceNotFoundException;
import ma.fstsettat.workflowrh.repository.RoleRepository;
import ma.fstsettat.workflowrh.repository.UserProfileRepository;
import ma.fstsettat.workflowrh.repository.UserRepository;
import ma.fstsettat.workflowrh.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, UserProfileRepository userProfileRepository,
                           RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userProfileRepository = userProfileRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public UserResponseDTO createUser(CreateUserDTO dto) {
        if (userRepository.existsByEmail(dto.getEmail().trim())) {
            throw new EmailAlreadyExistsException("Un utilisateur avec cet email existe déjà");
        }

        Role role = roleRepository.findById(dto.getRoleId())
                .orElseThrow(() -> new ResourceNotFoundException("Rôle non trouvé avec l'id : " + dto.getRoleId()));

        User user = new User();
        user.setFirstName(dto.getFirstName().trim());
        user.setLastName(dto.getLastName().trim());
        user.setEmail(dto.getEmail().trim());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(role);
        user.setActive(true);

        User savedUser = userRepository.save(user);

        if (dto.getProfile() != null) {
            createOrUpdateProfile(savedUser, dto.getProfile());
        }

        return mapToResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<UserResponseDTO> rechercherUsers(String recherche, String role, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        PageRequest pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<User> result = userRepository.rechercheUsers(recherche, parseRole(role), pageable);
        List<UserResponseDTO> content = result.getContent().stream().map(this::mapToResponse).toList();
        return new PageResponseDTO<>(content, result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    private RoleName parseRole(String role) {
        if (role == null || role.isBlank()) {
            return null;
        }
        try {
            return RoleName.valueOf(role);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'id : " + id));
        return mapToResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'email : " + email));
        return mapToResponse(user);
    }

    @Override
    @Transactional
    public UserResponseDTO updateUser(Long id, UpdateUserDTO dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'id : " + id));

        if (dto.getFirstName() != null && !dto.getFirstName().isBlank()) {
            user.setFirstName(dto.getFirstName().trim());
        }
        if (dto.getLastName() != null && !dto.getLastName().isBlank()) {
            user.setLastName(dto.getLastName().trim());
        }
        if (dto.getEmail() != null && !dto.getEmail().isBlank()) {
            String normalizedEmail = dto.getEmail().trim();
            if (!normalizedEmail.equalsIgnoreCase(user.getEmail()) && userRepository.existsByEmail(normalizedEmail)) {
                throw new EmailAlreadyExistsException("Un utilisateur avec cet email existe déjà");
            }
            user.setEmail(normalizedEmail);
        }
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        if (dto.getRoleId() != null) {
            Role role = roleRepository.findById(dto.getRoleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Rôle non trouvé avec l'id : " + dto.getRoleId()));
            user.setRole(role);
        }
        if (dto.getProfile() != null) {
            createOrUpdateProfile(user, dto.getProfile());
        }

        User updatedUser = userRepository.save(user);
        return mapToResponse(updatedUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'id : " + id));
        // Perform logical delete to preserve history and avoid FK issues
        user.setActive(false);
        userRepository.save(user);
    }

    private UserResponseDTO mapToResponse(User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole() != null ? user.getRole().getName().name() : null);
        dto.setActive(user.isActive());
        dto.setCreatedAt(user.getCreatedAt());
        userProfileRepository.findByUser_Id(user.getId()).ifPresent(profile -> dto.setProfile(mapToProfile(profile)));
        return dto;
    }

    private void createOrUpdateProfile(User user, UserProfileDTO dto) {
        UserProfile profile = userProfileRepository.findByUser_Id(user.getId()).orElseGet(() -> {
            UserProfile newProfile = new UserProfile();
            newProfile.setUser(user);
            return newProfile;
        });
        applyProfile(profile, dto);
        userProfileRepository.save(profile);
    }

    private void applyProfile(UserProfile profile, UserProfileDTO dto) {
        profile.setTelephone(dto.getTelephone());
        profile.setCin(dto.getCin());
        profile.setEtablissement(dto.getEtablissement());
    }

    private UserProfileDTO mapToProfile(UserProfile profile) {
        UserProfileDTO dto = new UserProfileDTO();
        dto.setId(profile.getId());
        dto.setUserId(profile.getUser().getId());
        dto.setTelephone(profile.getTelephone());
        dto.setCin(profile.getCin());
        dto.setEtablissement(profile.getEtablissement());
        return dto;
    }
}
