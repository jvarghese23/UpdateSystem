package de.syp.infrastructure.persistence.repository;

import de.syp.domain.repository.SoftwareVersionRepository;
import de.syp.infrastructure.persistence.entity.ChannelType;
import de.syp.infrastructure.persistence.entity.RuleEntity;
import de.syp.infrastructure.persistence.entity.SoftwareVersionEntity;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementierung des SoftwareVersionRepository unter Verwendung von Hibernate Panache.
 * <p>
 * Diese Klasse ist für den Datenbankzugriff auf die Tabelle {@code software_version} zuständig.
 * Sie implementiert die grundlegenden CRUD-Operationen sowie spezifische Suchabfragen.
 * </p>
 */
@ApplicationScoped
public class SoftwareVersionRepositoryImpl implements SoftwareVersionRepository, PanacheRepositoryBase<SoftwareVersionEntity,Integer> {

    /**
     * Ruft eine Liste von Softwareversionen ab, die optional nach verschiedenen Kriterien gefiltert werden kann.
     * Die Filter werden mit einer UND-Verknüpfung kombiniert.
     *
     * @param modelId Die ID des zugehörigen Modells (optional).
     * @param major   Die Hauptversionsnummer (Major Version) (optional).
     * @param channel Der Release-Kanal (z.B. "stable", "beta") als String (optional).
     * Wird in {@link ChannelType} umgewandelt.
     * @return Eine Liste von {@link SoftwareVersionEntity}, die den Kriterien entsprechen.
     * @throws IllegalArgumentException Wenn der übergebene Channel-String keinem gültigen Enum-Wert entspricht.
     */
    @Override
    public List<SoftwareVersionEntity> listAllSoftwareVersions(Integer modelId, Integer major, String channel) {

        Map<String, Object> params = new HashMap<>();
        String query = "1=1";

        if (modelId != null) {
            query += " AND model.id = :modelId";
            params.put("modelId", modelId);
        }

        if (major != null) {
            query += " AND version_major = :major";
            params.put("major", major);
        }

        if (channel != null) {
            ChannelType channelType = ChannelType.valueOf(channel);
            query += " AND channel = :channel";
            params.put("channel", channelType);
        }

        return list(query, params);
    }

    /**
     * Sucht eine Softwareversion anhand ihrer eindeutigen Build-Nummer.
     *
     * @param buildNr Die Build-Nummer (Primärschlüssel).
     * @return Die gefundene {@link SoftwareVersionEntity} oder {@code null}, wenn kein Eintrag existiert.
     */
    @Override
    public SoftwareVersionEntity findSoftwareVersionById(Integer buildNr) {
        return findById(buildNr);
    }

    /**
     * Erstellt eine neue Softwareversion in der Datenbank.
     * <p>
     * Folgende Validierungen werden durchgeführt:
     * <ul>
     * <li>Das Objekt und die Build-Nummer dürfen nicht null sein.</li>
     * <li>Das verknüpfte Modell darf nicht null sein.</li>
     * <li>Es darf noch keine Version mit dieser Build-Nummer existieren (Duplikatprüfung).</li>
     * </ul>
     * </p>
     *
     * @param softwareVersionEntity Die zu speichernde Entität.
     * @return Die persistierte Entität oder {@code null}, wenn eine Validierung fehlschlägt.
     */
    @Override
    public SoftwareVersionEntity createSoftwareVersion(SoftwareVersionEntity softwareVersionEntity) {

        if(softwareVersionEntity == null || softwareVersionEntity.getBuild_number() == null)
            return null;

        if(softwareVersionEntity.getModel() == null)
            return null;

        if(findSoftwareVersionById(softwareVersionEntity.getBuild_number()) != null)
            return null;

        persist(softwareVersionEntity);
        return softwareVersionEntity;
    }

    /**
     * Aktualisiert eine bestehende Softwareversion.
     * <p>
     * Verwendet {@code merge}, um die Entität zu aktualisieren.
     * Die Aktualisierung schlägt fehl, wenn die Entität nicht existiert oder notwendige Daten fehlen.
     * </p>
     *
     * @param softwareVersionEntity Die Entität mit den neuen Daten.
     * @return Die aktualisierte Entität oder {@code null}, wenn die Entität nicht gefunden wurde oder ungültig ist.
     */
    @Override
    public SoftwareVersionEntity updateSoftwareVersion(SoftwareVersionEntity softwareVersionEntity) {

        if(softwareVersionEntity == null || softwareVersionEntity.getBuild_number() == null)
            return null;

        if(softwareVersionEntity.getModel() == null)
            return null;

        if(findSoftwareVersionById(softwareVersionEntity.getBuild_number()) == null)
            return null;

        getEntityManager().merge(softwareVersionEntity);
        return softwareVersionEntity;
    }

    /**
     * Löscht eine Softwareversion anhand ihrer Build-Nummer.
     * <p>
     * Es wird eine Prüfung auf referenzielle Integrität durchgeführt:
     * Die Softwareversion wird <b>nicht</b> gelöscht, wenn noch Regeln ({@link RuleEntity}) existieren,
     * die dieser Version zugeordnet sind.
     * </p>
     *
     * @param buildNr Die Build-Nummer der zu löschenden Version.
     * @return {@code true}, wenn das Löschen erfolgreich war; {@code false}, wenn der Eintrag nicht gefunden wurde
     * oder noch abhängige Regeln existieren.
     */
    @Override
    public boolean deleteSoftwareVersion(Integer buildNr) {

        SoftwareVersionEntity softwareVersionEntity = findSoftwareVersionById(buildNr);

        if(softwareVersionEntity == null)
            return false;

        List<RuleEntity> ruleEntityList = softwareVersionEntity.getRuleList();

        if(ruleEntityList != null && !ruleEntityList.isEmpty())
            return false;

        delete(softwareVersionEntity);
        return true;
    }
}