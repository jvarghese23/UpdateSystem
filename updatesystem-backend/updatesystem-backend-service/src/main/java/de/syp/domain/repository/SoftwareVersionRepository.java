package de.syp.domain.repository;

import de.syp.infrastructure.persistence.entity.SoftwareVersionEntity;
import java.util.List;

public interface SoftwareVersionRepository {

    List<SoftwareVersionEntity> listAllSoftwareVersions(Integer modelId, Integer major, String channel);
    SoftwareVersionEntity findSoftwareVersionById(Integer buildNr);
    SoftwareVersionEntity createSoftwareVersion(SoftwareVersionEntity softwareVersionEntity);
    SoftwareVersionEntity updateSoftwareVersion(SoftwareVersionEntity softwareVersionEntity);
    boolean deleteSoftwareVersion(Integer buildNr);
}
