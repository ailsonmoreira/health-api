package com.healthcare.api.service;
import com.healthcare.api.entity.Citizen;
import com.healthcare.api.entity.Residence;
import com.healthcare.api.exceptions.DifferentMicroAreaException;
import com.healthcare.api.repository.CitizenRepository;
import com.healthcare.api.repository.ResidenceRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CitizenLinkageService {

    private final CitizenRepository citizenRepository;
    private final ResidenceRepository residenceRepository;

    public CitizenLinkageService(
            CitizenRepository citizenRepository,
            ResidenceRepository residenceRepository
    ) {
        this.citizenRepository = citizenRepository;
        this.residenceRepository = residenceRepository;
    }

    public void resolve(Citizen citizen) {

        resolveCurrentCitizen(citizen);

        resolvePendingDependents(citizen);
    }

    private void resolveCurrentCitizen(Citizen citizen) {

        Citizen familyResponsible = null;

        // Procura o responsável familiar
        if (citizen.getCpfResponsibleFamily() != null) {

            familyResponsible = citizenRepository
                    .findByCpf(citizen.getCpfResponsibleFamily())
                    .orElse(null);

            if (familyResponsible != null) {

                validateMicroArea(citizen, familyResponsible);

                citizen.setFamilyResponsible(familyResponsible);
            }
        }

        // Herda a residência do responsável
        if (citizen.getResidence() == null &&
                familyResponsible != null) {

            citizen.setResidence(
                    familyResponsible.getResidence()
            );
        }

        // Procura residência onde ele é o responsável
        if (citizen.getResidence() == null) {

            residenceRepository
                    .findByCpfResponsible(citizen.getCpf())
                    .ifPresent(residence -> {

                        citizen.setResidence(residence);
                        residence.setResponsible(citizen);
                    });
        }
    }

    private void resolvePendingDependents(Citizen citizen) {

        List<Citizen> dependents =
                citizenRepository.findAllByCpfResponsibleFamilyAndFamilyResponsibleIsNull(
                        citizen.getCpf()
                );

        for (Citizen dependent : dependents) {

            validateMicroArea(dependent, citizen);

            dependent.setFamilyResponsible(citizen);

            if (dependent.getResidence() == null) {
                dependent.setResidence(citizen.getResidence());
            }
        }

        citizenRepository.saveAll(dependents);
    }

    public void resolveResidence(Residence residence) {

        if (residence.getCpfResponsible() == null) {
            return;
        }

        citizenRepository.findByCpf(residence.getCpfResponsible())
                .ifPresent(citizen -> {

                    validateMicroArea(citizen, residence);

                    residence.setResponsible(citizen);
                    citizen.setResidence(residence);
                });
    }

    private void validateMicroArea(
            Citizen citizen,
            Citizen familyResponsible
    ) {

        if (!citizen.getMicroArea()
                .equals(familyResponsible.getMicroArea())) {

            throw new DifferentMicroAreaException(
                    "Family responsible belongs to another micro area."
            );
        }
    }

    private void validateMicroArea(
            Citizen citizen,
            Residence residence
    ) {
        if (!citizen.getMicroArea().equals(residence.getMicroArea())) {
            throw new DifferentMicroAreaException(
                    "Citizen and residence belong to different micro areas."
            );
        }
    }
}