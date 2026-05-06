package de.syp.domain.repository;

import de.syp.infrastructure.persistence.entity.ModelEntity;
import java.util.List;

public interface ModelRepository {

    List<ModelEntity> listAllModels(String name);
    ModelEntity findModelById(Integer id);
    ModelEntity createModel(ModelEntity modelEntity);
    ModelEntity updateModel(ModelEntity modelEntity);
    boolean deleteModel(Integer id);
}
