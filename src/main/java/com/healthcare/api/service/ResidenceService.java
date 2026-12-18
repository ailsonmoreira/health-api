package com.healthcare.api.service;

import com.healthcare.api.dto.ResidenceCreateDTO;
import com.healthcare.api.dto.ResidenceResponseDTO;
import com.healthcare.api.dto.ResidenceUpdateDTO;
import com.healthcare.api.entity.Residence;
import com.healthcare.api.entity.User;
import com.healthcare.api.enums.Role;
import com.healthcare.api.exceptions.ResidenceNotFoundException;
import com.healthcare.api.mapper.ResidenceMapper;
import com.healthcare.api.repository.ResidenceRepository;
import com.healthcare.api.security.AccessControlService;
import com.healthcare.api.security.AuthenticatedUserService;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class ResidenceService {
    private final ResidenceRepository repository;
    private final ResidenceMapper mapper;
    private final AuthenticatedUserService authenticatedUserService;
    private final AccessControlService accessControlService;
    private final CitizenLinkageService linkageService;

    private Residence getAuthorizedResidence(Long id) {

        User loggedUser =
                authenticatedUserService.getCurrentUser();

        Residence residence = repository.findById(id)
                .orElseThrow(() ->
                        new ResidenceNotFoundException(id)
                );

        accessControlService.validateResidenceAccess(
                loggedUser,
                residence
        );

        return residence;
    }

    public ResidenceService(ResidenceRepository repository,
                            ResidenceMapper mapper, AuthenticatedUserService authenticatedUserService, AccessControlService accessControlService, CitizenLinkageService linkageService) {
        this.repository = repository;
        this.mapper = mapper;
        this.authenticatedUserService = authenticatedUserService;
        this.accessControlService = accessControlService;
        this.linkageService = linkageService;
    }

    public ResidenceResponseDTO create(ResidenceCreateDTO dto) {

        Residence residence = mapper.toEntity(dto);

        User loggedUser =
                authenticatedUserService.getCurrentUser();

        defineMicroArea(
                residence,
                dto,
                loggedUser
        );

        Residence saved =
                repository.save(residence);

        linkageService.resolveResidence(saved);

        return mapper.toDTO(saved);
    }

    private void defineMicroArea (Residence residence, ResidenceCreateDTO dto, User loggedUser) {
        if (loggedUser.getRole() == Role.ADMIN) {
            residence.setMicroArea(dto.microArea());
            return;
        }

        residence.setMicroArea(
                loggedUser.getMicroArea()
        );
    }

    public Page<ResidenceResponseDTO> findAll(Pageable pageable) {
        User loggedUser =
                authenticatedUserService.getCurrentUser();

        Page<Residence> residences;

        if(loggedUser.getRole() == Role.ADMIN) {
            residences = repository.findAll(pageable);
        }else {
            residences = repository.findAllByMicroArea(loggedUser.getMicroArea(), pageable);
        }

        return residences.map(mapper::toDTO);
    }

    public ResidenceResponseDTO findById(Long id) {

        return mapper.toDTO(
                getAuthorizedResidence(id)
        );
    }

    public ResidenceResponseDTO update(
            Long id,
            ResidenceUpdateDTO dto
    ) {

        Residence residence =
                getAuthorizedResidence(id);

        mapper.updateEntity(
                residence,
                dto
        );

        Residence updated =
                repository.save(residence);

        return mapper.toDTO(updated);
    }

}
