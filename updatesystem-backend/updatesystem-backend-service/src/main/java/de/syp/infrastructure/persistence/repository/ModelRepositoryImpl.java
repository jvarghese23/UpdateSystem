package de.syp.infrastructure.persistence.repository;

import de.syp.domain.repository.ModelRepository;
import de.syp.infrastructure.persistence.entity.ModelEntity;
import de.syp.infrastructure.persistence.entity.RuleEntity;
import de.syp.infrastructure.persistence.entity.SoftwareVersionEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementierung des ModelRepository unter Verwendung von Hibernate Panache.
 * Diese Klasse ist für den direkten Datenbankzugriff und die Verwaltung
 * der {@link ModelEntity} zuständig.
 */
@ApplicationScoped
public class ModelRepositoryImpl implements ModelRepository, PanacheRepositoryBase<ModelEntity,Integer> {

    /**
     * Ruft eine Liste von Modellen ab.
     * Wenn ein Name übergeben wird, wird die Liste nach diesem Namen gefiltert.
     * Andernfalls werden alle Modelle zurückgegeben.
     *
     * @param name Der Name, nach dem gefiltert werden soll (kann null sein).
     * @return Eine Liste von {@link ModelEntity}, die den Kriterien entsprechen.
     */
    @Override
    public List<ModelEntity> listAllModels(String name) {

        Map<String, Object> params = new HashMap<>();
        String query = "1=1";

        if(name != null){
            query += " AND name = :name";
            params.put("name", name);
        }

        return list(query, params);
    }

    /**
     * Sucht ein Modell anhand seiner eindeutigen ID.
     *
     * @param id Die ID des gesuchten Modells.
     * @return Die gefundene {@link ModelEntity} oder null, wenn kein Eintrag existiert.
     */
    @Override
    public ModelEntity findModelById(Integer id) {
        return findById(id);
    }

    /**
     * Erstellt ein neues Modell in der Datenbank.
     * Die Methode prüft, ob das übergebene Objekt oder die ID null ist,
     * und stellt sicher, dass noch kein Modell mit dieser ID existiert.
     *
     * @param modelEntity Die zu speichernde Entität.
     * @return Die persistierte {@link ModelEntity} oder null, wenn die Validierung fehlschlägt.
     */
    @Override
    public ModelEntity createModel(ModelEntity modelEntity) {

        if(modelEntity == null || modelEntity.getId() == null)
            return null;

        if(findModelById(modelEntity.getId()) != null)
            return null;

        persist(modelEntity);
        return modelEntity;
    }

    /**
     * Aktualisiert ein bestehendes Modell in der Datenbank.
     * Führt einen Merge durch, sofern das Modell bereits existiert.
     *
     * @param modelEntity Die Entität mit den aktualisierten Daten.
     * @return Die aktualisierte {@link ModelEntity} oder null, wenn das Modell nicht existiert.
     */
    @Override
    public ModelEntity updateModel(ModelEntity modelEntity) {

        if(modelEntity == null || modelEntity.getId() == null)
            return null;

        if(findModelById(modelEntity.getId()) == null)
            return null;

        getEntityManager().merge(modelEntity);
        return modelEntity;
    }

    /**
     * Löscht ein Modell anhand seiner ID.
     * Es wird eine Prüfung auf referenzielle Integrität durchgeführt:
     * Das Modell wird NICHT gelöscht, wenn es verknüpfte Softwareversionen gibt,
     * die wiederum Regeln besitzen.
     *
     * @param id Die ID des zu löschenden Modells.
     * @return true, wenn das Löschen erfolgreich war; false, wenn das Modell nicht gefunden wurde oder Abhängigkeiten existieren.
     */
    @Override
    public boolean deleteModel(Integer id) {

        ModelEntity modelEntity = findModelById(id);

        if(modelEntity == null)
            return false;

        List<SoftwareVersionEntity> softwareVersionEntityList = modelEntity.getSoftwareVersionList();

        if(softwareVersionEntityList != null) {
            for (SoftwareVersionEntity softwareVersionEntity : softwareVersionEntityList) {
                List<RuleEntity> ruleEntityList = softwareVersionEntity.getRuleList();

                if (ruleEntityList != null && !ruleEntityList.isEmpty())
                    return false;
            }
        }

        delete(modelEntity);
        return true;
    }
}