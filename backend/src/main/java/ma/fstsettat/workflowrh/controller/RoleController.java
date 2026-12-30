package ma.fstsettat.workflowrh.controller;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import ma.fstsettat.workflowrh.dto.role.RoleResponseDTO;
import ma.fstsettat.workflowrh.repository.RoleRepository;

@RestController
@RequestMapping("/api")
public class RoleController {

    private final RoleRepository roleRepository;

    public RoleController(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @GetMapping("/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RoleResponseDTO>> getRoles() {
        List<RoleResponseDTO> roles = roleRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(role -> new RoleResponseDTO(role.getId(), role.getName().name()))
                .toList();

        return ResponseEntity.ok(roles);
    }
}