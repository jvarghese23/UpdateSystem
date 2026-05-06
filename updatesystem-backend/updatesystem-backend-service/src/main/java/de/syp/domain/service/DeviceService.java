package de.syp.domain.service;

import de.syp.domain.repository.RuleRepository;
import de.syp.infrastructure.persistence.entity.ConditionEntity;
import de.syp.infrastructure.persistence.entity.OperatorType;
import de.syp.infrastructure.persistence.entity.RuleEntity;
import de.syp.infrastructure.persistence.entity.SoftwareVersionEntity;
import de.syp.spec.dto.PollForUpdatesRequest;
import de.syp.spec.dto.SoftwareVersion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Service zur Verwaltung von Geräteanfragen und zur Ermittlung passender Software-Updates
 * basierend auf definierten Regeln und Attributen.
 */
@ApplicationScoped
public class DeviceService {
    private final RuleRepository ruleRepository;
    private final SoftwareVersionService softwareVersionService;

    /**
     * Konstruktor für die Dependency Injection.
     *
     * @param ruleRepository           Das Repository für den Zugriff auf Regel-Entitäten.
     * @param softwareVersionService   Service zur Konvertierung von Software-Versionen.
     */
    @Inject
    public DeviceService(final RuleRepository ruleRepository, final SoftwareVersionService softwareVersionService){
        this.ruleRepository = ruleRepository;
        this.softwareVersionService = softwareVersionService;
    }

    /**
     * Ermittelt die passende Software-Version für eine Update-Anfrage.
     * Die Auswahl erfolgt durch Abgleich der Geräte-Attribute mit den hinterlegten Regeln.
     * Es wird die Regel mit den meisten Bedingungen bevorzugt (Spezialisierung).
     * Bei Gleichstand zählt die höchste Build-Nummer.
     *
     * @param pollForUpdatesRequest Die Anfrage-Daten des Geräts (Modell, Build-Nr, Channel, Attribute).
     * @return Die passende {@link SoftwareVersion} oder {@code null}, wenn kein Update verfügbar ist.
     */
    public SoftwareVersion getSoftwareversion(PollForUpdatesRequest pollForUpdatesRequest){
        if(pollForUpdatesRequest == null)
            return null;

        Integer modelId = pollForUpdatesRequest.getModelId();
        Integer currentBuildNr = pollForUpdatesRequest.getCurrentBuildNr();
        String channel = pollForUpdatesRequest.getChannel().value();
        Map<String, String> attributes = pollForUpdatesRequest.getAttributes();

        if(attributes == null)
            attributes = Map.of();

        List<RuleEntity> selectedRules = ruleRepository.getRules(modelId, channel);
        List<RuleEntity> matchingRules = new ArrayList<>();

        for (RuleEntity rule : selectedRules) {
            if (matching(rule, attributes))
                matchingRules.add(rule);
        }

        if (matchingRules.isEmpty())
            return null;

        int maxConditions = 0;

        for(RuleEntity rule : matchingRules){
            int currentSize = rule.getConditionEntityList().size();
            if(currentSize > maxConditions)
                maxConditions = currentSize;
        }

        RuleEntity bestRule = null;

        for(RuleEntity rule : matchingRules){
            if(rule.getConditionEntityList().size() == maxConditions)
                if(bestRule == null || rule.getSoftware_version().getBuild_number() > bestRule.getSoftware_version().getBuild_number())
                    bestRule = rule;
        }

        if(bestRule == null)
            return null;

        SoftwareVersionEntity softwareVersionEntity = bestRule.getSoftware_version();

        if(softwareVersionEntity.getBuild_number() <= currentBuildNr)
            return null;

        return softwareVersionService.convertEntityToDTO(softwareVersionEntity);
    }

    /**
     * Prüft, ob eine Regel auf die gegebenen Geräte-Attribute zutrifft.
     * Eine Regel matcht, wenn alle ihre Bedingungen (EQUALS oder NOT_EQUALS) erfüllt sind.
     *
     * @param rule       Die zu prüfende Regel-Entität.
     * @param attributes Die Attribute des anfragenden Geräts.
     * @return {@code true}, wenn alle Bedingungen erfüllt sind oder keine Bedingungen existieren, sonst {@code false}.
     */
    private boolean matching(RuleEntity rule, Map<String, String> attributes) {
        List<ConditionEntity> conditions = rule.getConditionEntityList();

        if (conditions == null || conditions.isEmpty())
            return true;

        for (ConditionEntity cond : conditions) {
            String deviceValue = attributes.get(cond.getAttribute());

            if (deviceValue == null)
                return false;

            boolean condMatch = false;

            if (cond.getOperator() == OperatorType.EQUALS)
                condMatch = deviceValue.equalsIgnoreCase(cond.getValue());
            else if (cond.getOperator() == OperatorType.NOT_EQUALS)
                condMatch = !deviceValue.equalsIgnoreCase(cond.getValue());

            if (!condMatch)
                return false;
        }

        return true;
    }
}