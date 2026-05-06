package de.syp.domain.service;

import de.syp.domain.repository.RuleRepository;
import de.syp.domain.repository.SoftwareVersionRepository;
import de.syp.infrastructure.persistence.entity.ConditionEntity;
import de.syp.infrastructure.persistence.entity.OperatorType;
import de.syp.infrastructure.persistence.entity.RuleEntity;
import de.syp.spec.dto.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Service-Klasse für die Verwaltung von Regeln (Rules).
 * Diese Klasse beinhaltet die Geschäftslogik, validiert die Zugehörigkeit von Regeln
 * zu Modellen und Softwareversionen und transformiert Daten zwischen DTOs und Entitäten.
 */
@ApplicationScoped
public class RuleService {
    private final RuleRepository ruleRepository;
    private final SoftwareVersionRepository softwareVersionRepository;

    @Inject
    public RuleService(final RuleRepository ruleRepository, final SoftwareVersionRepository softwareVersionRepository){
        this.ruleRepository = ruleRepository;
        this.softwareVersionRepository = softwareVersionRepository;
    }

    public boolean hasRuleConflict(RuleEntity newRule, Integer modelId) {
        List<RuleEntity> existingRules = ruleRepository.listAllRules(modelId, null, null);
        List<ConditionEntity> newConditions = newRule.getConditionEntityList();

        if(newConditions == null || newConditions.isEmpty())
            return false;

        for (RuleEntity existingRule : existingRules) {
            List<ConditionEntity> existingConditions = existingRule.getConditionEntityList();

            if(existingConditions == null || existingConditions.isEmpty())
                return false;

            if (existingConditions.size() == newConditions.size())
                if (!haveSameAttributes(newConditions, existingConditions))
                    return true;
        }

        return false;
    }

    public boolean haveSameAttributes(List<ConditionEntity> newConditions, List<ConditionEntity> existingConditions) {
        if (newConditions.size() != existingConditions.size())
            return false;

        for (ConditionEntity newCond : newConditions) {
            boolean found = false;
            for (ConditionEntity existCond : existingConditions) {
                if (newCond.getAttribute().equals(existCond.getAttribute())) {
                    found = true;
                    break;
                }
            }
            if (!found)
                return false;
        }

        return true;
    }

    /**
     * Ruft eine Liste von Regeln basierend auf Filterkriterien ab.
     * Die Ergebnisse werden von internen Entitäten in DTOs umgewandelt.
     *
     * @param modelId Die ID des Modells (optionaler Filter).
     * @param buildNr Die Build-Nummer der Softwareversion (optionaler Filter).
     * @param active  Der Status der Regel (optionaler Filter).
     * @return Eine Liste von {@link Rule} DTOs.
     */
    public List<Rule> listAllRules(Integer modelId, Integer buildNr, Boolean active){
        return ruleRepository
                .listAllRules(modelId, buildNr, active)
                .stream()
                .map(this::convertEntityToDTO)
                .toList();
    }

    /**
     * Sucht eine spezifische Regel anhand ihrer UUID und validiert den Kontext.
     * Es wird geprüft, ob die gefundene Regel tatsächlich zu der angegebenen
     * Modell-ID und Build-Nummer gehört, um inkonsistente Zugriffe zu verhindern.
     *
     * @param modelId Die ID des Modells (Kontext).
     * @param buildNr Die Build-Nummer der Softwareversion (Kontext).
     * @param id      Die UUID der gesuchten Regel.
     * @return Das {@link Rule} DTO oder null, wenn nicht gefunden oder der Kontext nicht passt.
     */
    @Transactional
    public Rule findRuleById(Integer modelId, Integer buildNr, UUID id){

        RuleEntity ruleEntity = ruleRepository.findRuleById(id);

        if(ruleEntity == null || ruleEntity.getSoftware_version() == null)
            return null;

        if(!ruleEntity.getSoftware_version().getBuild_number().equals(buildNr))
            return null;

        if(!ruleEntity.getSoftware_version().getModel().getId().equals(modelId))
            return null;

        return convertEntityToDTO(ruleEntity);
    }

    /**
     * Erstellt eine neue Regel für eine spezifische Softwareversion und ein Modell.
     * Validiert, ob die referenzierte Softwareversion zum angegebenen Modell gehört.
     *
     * @param modelId   Die ID des Modells.
     * @param buildNr   Die Build-Nummer der Softwareversion.
     * @param ruleInput Das Eingabe-DTO mit den Regeldaten.
     * @return Die erstellte {@link Rule} als DTO oder null bei Fehlern.
     */
    @Transactional
    public Rule createRule(Integer modelId, Integer buildNr, RuleInput ruleInput){

        if(ruleInput == null)
            return null;

        RuleEntity ruleEntity = convertDTOToEntity(ruleInput, buildNr);

        if(!ruleEntity.getSoftware_version().getModel().getId().equals(modelId))
            return null;

        if(hasRuleConflict(ruleEntity, modelId))
            return null;

        RuleEntity ruleEntityCreated = ruleRepository.createRule(ruleEntity);

        if(ruleEntityCreated == null)
            return null;

        return convertEntityToDTO(ruleEntityCreated);
    }

    /**
     * Schaltet eine Regel aktiv oder inaktiv (Toggle).
     * Validiert vor der Änderung, ob die Regel zum angegebenen Modell und zur Build-Nummer gehört.
     * Die eigentliche Logik (z.B. Löschen ersetzter Regeln) liegt im Repository.
     *
     * @param modelId                 Die ID des Modells.
     * @param buildNr                 Die Build-Nummer der Softwareversion.
     * @param id                      Die UUID der zu ändernden Regel.
     * @param toggleRuleActiveRequest Request-Objekt mit dem neuen Status.
     * @return Die aktualisierte {@link Rule} als DTO oder null bei Validierungsfehlern.
     */
    @Transactional
    public Rule toggleRuleActive(Integer modelId, Integer buildNr, UUID id, ToggleRuleActiveRequest toggleRuleActiveRequest){

        RuleEntity ruleEntity = ruleRepository.findRuleById(id);

        if(toggleRuleActiveRequest == null || toggleRuleActiveRequest.getActive() == null)
            return null;

        if(ruleEntity == null || ruleEntity.getSoftware_version() == null)
            return null;

        if(!ruleEntity.getSoftware_version().getBuild_number().equals(buildNr))
            return null;

        if(!ruleEntity.getSoftware_version().getModel().getId().equals(modelId))
            return null;

        Boolean active = toggleRuleActiveRequest.getActive();

        RuleEntity ruleEntityToggled = ruleRepository.toggleRuleActive(id, active);

        if(ruleEntityToggled == null)
            return null;

        return convertEntityToDTO(ruleEntityToggled);
    }

    /**
     * Löscht eine Regel anhand ihrer ID.
     * Führt eine Sicherheitsprüfung durch, ob die Regel zum übergebenen Kontext (Modell/Build) gehört.
     *
     * @param modelId Die ID des Modells.
     * @param buildNr Die Build-Nummer der Softwareversion.
     * @param id      Die UUID der zu löschenden Regel.
     * @return true, wenn erfolgreich gelöscht, sonst false.
     */
    @Transactional
    public boolean deleteRule(Integer modelId, Integer buildNr, UUID id){

        RuleEntity ruleEntity = ruleRepository.findRuleById(id);

        if(ruleEntity == null || ruleEntity.getSoftware_version() == null)
            return false;

        if(!ruleEntity.getSoftware_version().getBuild_number().equals(buildNr))
            return false;

        if(!ruleEntity.getSoftware_version().getModel().getId().equals(modelId))
            return false;

        return ruleRepository.deleteRule(id);
    }

    /**
     * Hilfsmethode: Konvertiert eine Datenbank-Entität in ein Ausgabe-DTO.
     * Wandelt auch alle zugehörigen Bedingungen (Conditions) um.
     *
     * @param ruleEntity Die Quell-Entität.
     * @return Das Ziel-DTO {@link Rule}.
     */
    private Rule convertEntityToDTO(final RuleEntity ruleEntity){

        Rule rule = new Rule();
        rule.setId(ruleEntity.getUuid());
        rule.setActive(ruleEntity.getActive());
        rule.setDescription(ruleEntity.getDescription());

        List<Condition> conditionList = new ArrayList<>();

        for(ConditionEntity conditionEntity : ruleEntity.getConditionEntityList()){

            Condition condition = new Condition();
            condition.setId(conditionEntity.getUuid());
            condition.setAttribute(conditionEntity.getAttribute());
            condition.setValue(conditionEntity.getValue());
            condition.setOperator(Condition.OperatorEnum.valueOf(conditionEntity.getOperator().name()));
            conditionList.add(condition);
        }

        rule.setConditions(conditionList);
        return rule;
    }

    /**
     * Hilfsmethode: Konvertiert ein Eingabe-DTO in eine Datenbank-Entität.
     * Setzt dabei auch Referenzen zur Softwareversion und ggf. zu einer zu ersetzenden Regel.
     *
     * @param ruleInput Das Eingabe-DTO.
     * @param buildNr   Die ID der verknüpften Softwareversion.
     * @return Die vorbereitete {@link RuleEntity}.
     */
    private RuleEntity convertDTOToEntity(final RuleInput ruleInput, Integer buildNr){

        RuleEntity ruleEntity = new RuleEntity();
        ruleEntity.setUuid(null);
        ruleEntity.setActive(false);
        ruleEntity.setDescription(ruleInput.getDescription());
        ruleEntity.setSoftware_version(softwareVersionRepository.findSoftwareVersionById(buildNr));

        if(ruleInput.getReplaces() != null)
            ruleEntity.setRule(ruleRepository.findRuleById(ruleInput.getReplaces()));

        List<ConditionEntity> conditionEntityList = new ArrayList<>();

        for(ConditionInput conditionInput : ruleInput.getConditions()){

            ConditionEntity conditionEntity = new ConditionEntity();
            conditionEntity.setUuid(null);
            conditionEntity.setAttribute(conditionInput.getAttribute());
            conditionEntity.setValue(conditionInput.getValue());
            conditionEntity.setOperator(OperatorType.valueOf(conditionInput.getOperator().name()));
            conditionEntity.setRule(ruleEntity);
            conditionEntityList.add(conditionEntity);
        }

        ruleEntity.setConditionEntityList(conditionEntityList);
        return ruleEntity;
    }
}