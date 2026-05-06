package de.syp.infrastructure.persistence.repository;

import de.syp.domain.repository.RuleRepository;
import de.syp.infrastructure.persistence.entity.ChannelType;
import de.syp.infrastructure.persistence.entity.RuleEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Implementierung des RuleRepository unter Verwendung von Hibernate Panache.
 * Diese Klasse kapselt den Datenzugriff und die Persistenzlogik für {@link RuleEntity}.
 */
@ApplicationScoped
public class RuleRepositoryImpl implements RuleRepository, PanacheRepositoryBase<RuleEntity,UUID> {

    private record CacheKey(Integer modelId, String channel) {}
    private final Map<CacheKey, List<RuleEntity>> cache = new HashMap<>();

    public void invalidateCache() {
        cache.clear();
    }

    public int cacheSize() {
        return cache.size();
    }

    public boolean isCached(Integer modelId, String channel) {
        return cache.containsKey(new CacheKey(modelId, channel));
    }

    /**
     * Listet alle Regeln basierend auf den übergebenen Filterkriterien auf.
     * Die Filter sind optional; ist ein Parameter null, wird er ignoriert.
     *
     * @param modelId Die ID des Modells (optional).
     * @param buildNr Die ID der Softwareversion (Build Number) (optional).
     * @param active  Der Aktiv-Status der Regel (optional).
     * @return Eine Liste aller passenden {@link RuleEntity}-Objekte.
     */
    @Override
    public List<RuleEntity> listAllRules(Integer modelId, Integer buildNr, Boolean active) {

        Map<String, Object> params = new HashMap<>();
        String query = "1=1";

        if(modelId != null){
            query += " AND software_version.model.id = :modelId";
            params.put("modelId", modelId);
        }

        if(buildNr != null){
            query += " AND software_version.id = :buildNr";
            params.put("buildNr", buildNr);
        }

        if(active != null){
            query += " AND active = :active";
            params.put("active", active);
        }

        return list(query, params);
    }

    @Override
    public List<RuleEntity> getRules(Integer modelId, String channel) {
        CacheKey key = new CacheKey(modelId, channel);

        if(cache.containsKey(key))
            return cache.get(key);

        List<RuleEntity> rules = list(
                "software_version.model.id = :modelId " +
                        "AND software_version.channel = :channel " +
                        "AND active = true",
                Map.of(
                        "modelId", modelId,
                        "channel", ChannelType.valueOf(channel.toUpperCase())
                )
        );

        cache.put(key, rules);
        return rules;
    }

    /**
     * Findet eine Regel anhand ihrer UUID.
     *
     * @param id Die UUID der gesuchten Regel.
     * @return Die gefundene {@link RuleEntity} oder null, wenn nicht gefunden.
     */
    @Override
    public RuleEntity findRuleById(UUID id) {
        return findById(id);
    }

    /**
     * Persistiert eine neue Regel in der Datenbank.
     * <p>
     * Es gelten folgende Validierungen:
     * <ul>
     * <li>Die Regel darf nicht null sein.</li>
     * <li>Die Regel darf noch keine UUID besitzen (muss neu sein).</li>
     * <li>Eine Softwareversion muss zugewiesen sein.</li>
     * <li>Die Regel muss initial inaktiv sein (`active` = false).</li>
     * </ul>
     *
     * @param ruleEntity Die zu erstellende Regel.
     * @return Die persistierte Regel oder null, wenn die Validierung fehlschlug.
     */
    @Override
    public RuleEntity createRule(RuleEntity ruleEntity) {

        if(ruleEntity == null || ruleEntity.getUuid() != null)
            return null;

        if(ruleEntity.getSoftware_version() == null)
            return null;

        Boolean isActive = ruleEntity.getActive();

        if(isActive == null || isActive)
            return null;

        persist(ruleEntity);
        invalidateCache();
        return ruleEntity;
    }

    /**
     * Ändert den Aktiv-Status einer Regel.
     * <p>
     * Enthält spezielle Logik für das Ersetzen von Regeln:
     * Wenn eine Regel aktiviert wird (`active` = true) und diese Regel eine andere Regel ersetzt
     * (`replaces` bzw. `rule` ist gesetzt), wird:
     * <ol>
     * <li>Die Verknüpfung zur alten Regel gelöst (`setRule(null)`), um Constraints zu umgehen.</li>
     * <li>Die alte Regel deaktiviert.</li>
     * <li>Die alte Regel endgültig gelöscht.</li>
     * </ol>
     *
     * @param id     Die UUID der zu ändernden Regel.
     * @param active Der neue Status (true = aktiv, false = inaktiv).
     * @return Die aktualisierte Regel oder null, wenn Parameter ungültig waren.
     */
    @Override
    public RuleEntity toggleRuleActive(UUID id, Boolean active) {

        RuleEntity ruleEntity = findRuleById(id);

        if(ruleEntity == null || active == null)
            return null;

        RuleEntity ruleEntityReplaced = ruleEntity.getRule();
        ruleEntity.setActive(active);

        if(ruleEntityReplaced != null && active) {
            ruleEntity.setRule(null);
            ruleEntityReplaced.setActive(false);
            deleteRule(ruleEntityReplaced.getUuid());
        }

        invalidateCache();
        return ruleEntity;
    }

    /**
     * Löscht eine Regel aus der Datenbank.
     * <p>
     * Sicherheitsmechanismus: Es können nur inaktive Regeln gelöscht werden.
     * Versucht man, eine aktive Regel zu löschen, wird der Vorgang abgebrochen.
     *
     * @param id Die UUID der zu löschenden Regel.
     * @return true, wenn erfolgreich gelöscht; false, wenn nicht gefunden oder noch aktiv.
     */
    @Override
    public boolean deleteRule(UUID id) {

        RuleEntity ruleEntity = findRuleById(id);

        if(ruleEntity == null)
            return false;

        Boolean isActive = ruleEntity.getActive();

        if(isActive == null || isActive)
            return false;

        delete(ruleEntity);
        invalidateCache();
        return true;
    }
}