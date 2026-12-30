package ma.fstsettat.workflowrh.service.impl;

import java.util.List;
import ma.fstsettat.workflowrh.dto.modele.CreateModeleDocumentDTO;
import ma.fstsettat.workflowrh.dto.modele.ModeleDocumentResponseDTO;
import ma.fstsettat.workflowrh.dto.modele.UpdateModeleDocumentDTO;
import ma.fstsettat.workflowrh.entity.ModeleDocument;
import ma.fstsettat.workflowrh.enums.TypeDocument;
import ma.fstsettat.workflowrh.exception.BadRequestException;
import ma.fstsettat.workflowrh.exception.ResourceNotFoundException;
import ma.fstsettat.workflowrh.repository.ModeleDocumentRepository;
import ma.fstsettat.workflowrh.service.ModeleDocumentService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * FN10 - Implémentation de la bibliothèque des modèles de document.
 */
@Service
public class ModeleDocumentServiceImpl implements ModeleDocumentService {

    private final ModeleDocumentRepository repository;

    public ModeleDocumentServiceImpl(ModeleDocumentRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ModeleDocumentResponseDTO> lister() {
        return repository.findAllByOrderByNomAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ModeleDocumentResponseDTO getById(Long id) {
        return toResponse(findById(id));
    }

    @Override
    @Transactional
    public ModeleDocumentResponseDTO creer(CreateModeleDocumentDTO dto) {
        if (repository.existsByCode(dto.getCode())) {
            throw new BadRequestException("Un modèle existe déjà avec le code '" + dto.getCode() + "'");
        }
        ModeleDocument modele = new ModeleDocument();
        modele.setCode(dto.getCode());
        modele.setNom(dto.getNom());
        modele.setTypeDocument(dto.getTypeDocument());
        modele.setContenu(dto.getContenu());
        modele.setActive(true);
        return toResponse(repository.save(modele));
    }

    @Override
    @Transactional
    public ModeleDocumentResponseDTO modifier(Long id, UpdateModeleDocumentDTO dto) {
        ModeleDocument modele = findById(id);

        if (dto.getCode() != null && !dto.getCode().isBlank() && !dto.getCode().equals(modele.getCode())) {
            if (repository.existsByCodeAndIdNot(dto.getCode(), id)) {
                throw new BadRequestException("Un modèle existe déjà avec le code '" + dto.getCode() + "'");
            }
            modele.setCode(dto.getCode());
        }
        if (dto.getNom() != null && !dto.getNom().isBlank()) {
            modele.setNom(dto.getNom());
        }
        if (dto.getTypeDocument() != null) {
            modele.setTypeDocument(dto.getTypeDocument());
        }
        if (dto.getContenu() != null) {
            modele.setContenu(dto.getContenu());
        }
        return toResponse(repository.save(modele));
    }

    @Override
    @Transactional
    public ModeleDocumentResponseDTO changerActivation(Long id, boolean actif) {
        ModeleDocument modele = findById(id);
        modele.setActive(actif);
        return toResponse(repository.save(modele));
    }

    @Override
    @Transactional
    public void supprimer(Long id) {
        ModeleDocument modele = findById(id);
        repository.delete(modele);
    }

    @Override
    @Transactional(readOnly = true)
    public ModeleDocument resoudrePourType(TypeDocument typeDocument) {
        return repository.findFirstByTypeDocumentAndActiveTrueOrderByIdAsc(typeDocument)
                .orElse(null);
    }

    private ModeleDocument findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Modèle de document introuvable (id = " + id + ")"));
    }

    private ModeleDocumentResponseDTO toResponse(ModeleDocument modele) {
        ModeleDocumentResponseDTO dto = new ModeleDocumentResponseDTO();
        dto.setId(modele.getId());
        dto.setCode(modele.getCode());
        dto.setNom(modele.getNom());
        dto.setTypeDocument(modele.getTypeDocument());
        dto.setContenu(modele.getContenu());
        dto.setActive(modele.isActive());
        dto.setCreatedAt(modele.getCreatedAt());
        dto.setUpdatedAt(modele.getUpdatedAt());
        return dto;
    }
}