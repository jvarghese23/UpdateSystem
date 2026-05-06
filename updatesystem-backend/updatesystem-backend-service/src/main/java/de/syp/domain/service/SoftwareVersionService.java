package de.syp.domain.service;

import de.syp.domain.repository.SoftwareVersionRepository;
import de.syp.infrastructure.persistence.entity.*;
import de.syp.spec.dto.Model;
import de.syp.spec.dto.SoftwareVersion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

/**
 * Service-Klasse für die Verwaltung von Softwareversionen.
 * <p>
 * Dieser Service kapselt die Geschäftslogik für {@link SoftwareVersion}-Objekte.
 * Er fungiert als Mittler zwischen der API-Schicht (DTOs) und der Persistenzschicht (Repositories/Entities)
 * und stellt sicher, dass Softwareversionen konsistent zu ihren Modellen verwaltet werden.
 * </p>
 */
@ApplicationScoped
public class SoftwareVersionService {
    private final SoftwareVersionRepository softwareVersionRepository;

    /**
     * Konstruktor für Dependency Injection.
     *
     * @param softwareVersionRepository Das Repository für den Datenbankzugriff.
     */
    @Inject
    public SoftwareVersionService(final SoftwareVersionRepository softwareVersionRepository) {
        this.softwareVersionRepository = softwareVersionRepository;
    }

    /**
     * Ruft eine Liste von Softwareversionen ab, gefiltert nach Modell, Version und Kanal.
     *
     * @param modelId Die ID des Modells (Pflichtfeld in der REST-API, hier optional für Filterung).
     * @param major   Die Hauptversionsnummer (optional).
     * @param channel Der Release-Kanal (z.B. "stable", "beta") (optional).
     * @return Eine Liste von {@link SoftwareVersion} DTOs.
     */
    public List<SoftwareVersion> listAllSoftwareVersions(Integer modelId, Integer major, String channel){
        return softwareVersionRepository
                .listAllSoftwareVersions(modelId, major, channel)
                .stream()
                .map(this::convertEntityToDTO)
                .toList();
    }

    /**
     * Sucht eine spezifische Softwareversion anhand ihrer Build-Nummer und prüft die Zugehörigkeit zum Modell.
     * <p>
     * Diese Methode stellt sicher, dass die gefundene Version auch tatsächlich zu dem
     * übergebenen {@code modelId} gehört (Sicherheitscheck).
     * </p>
     *
     * @param modelId Die ID des Modells, zu dem die Version gehören muss.
     * @param buildNr Die Build-Nummer der Version.
     * @return Das {@link SoftwareVersion} DTO oder {@code null}, wenn nicht gefunden oder falsches Modell.
     */
    public SoftwareVersion findSoftwareVersionById(Integer modelId, Integer buildNr){

        SoftwareVersionEntity softwareVersionEntity = softwareVersionRepository.findSoftwareVersionById(buildNr);

        if(softwareVersionEntity == null || softwareVersionEntity.getModel() == null)
            return null;

        if(!softwareVersionEntity.getModel().getId().equals(modelId))
            return null;

        return convertEntityToDTO(softwareVersionEntity);
    }

    /**
     * Erstellt eine neue Softwareversion.
     * <p>
     * Validiert, ob die im DTO übergebene Modell-ID mit der Pfad-Variable {@code modelId} übereinstimmt.
     * </p>
     *
     * @param modelId         Die ID des Modells aus dem Pfad.
     * @param softwareVersion Das DTO mit den Daten der neuen Version.
     * @return Das erstellte DTO oder {@code null} bei Validierungsfehlern.
     */
    @Transactional
    public SoftwareVersion createSoftwareVersion(Integer modelId, SoftwareVersion softwareVersion){

        if(softwareVersion == null || softwareVersion.getModel() == null)
            return null;

        if(!softwareVersion.getModel().getId().equals(modelId))
            return null;

        SoftwareVersionEntity softwareVersionEntity = softwareVersionRepository.createSoftwareVersion(convertDTOToEntity(softwareVersion));

        if(softwareVersionEntity == null)
            return null;

        return convertEntityToDTO(softwareVersionEntity);
    }

    /**
     * Aktualisiert eine bestehende Softwareversion.
     * <p>
     * Prüft auf Konsistenz zwischen Pfad-Parametern (modelId, buildNr) und den Daten im DTO-Body.
     * </p>
     *
     * @param modelId         Die ID des Modells aus dem Pfad.
     * @param buildNr         Die Build-Nummer aus dem Pfad.
     * @param softwareVersion Das DTO mit den aktualisierten Daten.
     * @return Das aktualisierte DTO oder {@code null} bei Inkonsistenz oder Datenbankfehlern.
     */
    @Transactional
    public SoftwareVersion updateSoftwareVersion(Integer modelId, Integer buildNr, SoftwareVersion softwareVersion) {

        if(softwareVersion == null || softwareVersion.getModel() == null)
            return null;

        if(!softwareVersion.getModel().getId().equals(modelId))
            return null;

        if(!softwareVersion.getBuildNr().equals(buildNr))
            return null;

        SoftwareVersionEntity softwareVersionEntity = softwareVersionRepository.updateSoftwareVersion(convertDTOToEntity(softwareVersion));

        if(softwareVersionEntity == null)
            return null;

        return convertEntityToDTO(softwareVersionEntity);
    }

    /**
     * Löscht eine Softwareversion.
     * <p>
     * Bevor gelöscht wird, wird geprüft, ob die Version existiert und ob sie zum angegebenen Modell gehört.
     * </p>
     *
     * @param modelId Die ID des Modells.
     * @param buildNr Die Build-Nummer der zu löschenden Version.
     * @return {@code true} bei Erfolg, sonst {@code false}.
     */
    @Transactional
    public boolean deleteSoftwareVersion(Integer modelId, Integer buildNr) {

        SoftwareVersionEntity softwareVersionEntity = softwareVersionRepository.findSoftwareVersionById(buildNr);

        if(softwareVersionEntity == null || softwareVersionEntity.getModel() == null)
            return false;

        if(!softwareVersionEntity.getModel().getId().equals(modelId))
            return false;

        return softwareVersionRepository.deleteSoftwareVersion(buildNr);
    }

    /**
     * Konvertiert eine Datenbank-Entity in ein API-DTO.
     * Mappt Enum-Namen und verschachtelte Modell-Informationen.
     *
     * @param entity Die Quell-Entity.
     * @return Das Ziel-DTO.
     */
    SoftwareVersion convertEntityToDTO(final SoftwareVersionEntity entity){

        SoftwareVersion softwareVersion = new SoftwareVersion();
        softwareVersion.setBuildNr(entity.getBuild_number());
        softwareVersion.setMajor(entity.getVersion_major());
        softwareVersion.setMinor(entity.getVersion_minor());
        softwareVersion.setPatch(entity.getVersion_patch());
        softwareVersion.setUrl(entity.getUrl());
        softwareVersion.setInfo(entity.getInfo());

        SoftwareVersion.ChannelEnum channelEnum = SoftwareVersion.ChannelEnum.valueOf(entity.getChannel().name());
        softwareVersion.setChannel(channelEnum);

        Model model = new Model();
        model.setId(entity.getModel().getId());
        model.setName(entity.getModel().getName());
        softwareVersion.setModel(model);
        return softwareVersion;
    }

    /**
     * Konvertiert ein API-DTO in eine Datenbank-Entity.
     * Mappt Enum-Namen und verschachtelte Modell-Informationen.
     *
     * @param softwareVersion Das Quell-DTO.
     * @return Die Ziel-Entity.
     */
    private SoftwareVersionEntity convertDTOToEntity(final SoftwareVersion softwareVersion){

        SoftwareVersionEntity softwareVersionEntity = new SoftwareVersionEntity();
        softwareVersionEntity.setBuild_number(softwareVersion.getBuildNr());
        softwareVersionEntity.setVersion_major(softwareVersion.getMajor());
        softwareVersionEntity.setVersion_minor(softwareVersion.getMinor());
        softwareVersionEntity.setVersion_patch(softwareVersion.getPatch());
        softwareVersionEntity.setUrl(softwareVersion.getUrl());
        softwareVersionEntity.setInfo(softwareVersion.getInfo());

        ChannelType channelType = ChannelType.valueOf(softwareVersion.getChannel().name());
        softwareVersionEntity.setChannel(channelType);

        ModelEntity modelEntity = new ModelEntity();
        modelEntity.setId(softwareVersion.getModel().getId());
        modelEntity.setName(softwareVersion.getModel().getName());
        softwareVersionEntity.setModel(modelEntity);
        return softwareVersionEntity;
    }
}