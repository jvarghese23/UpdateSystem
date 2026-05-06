package de.syp.domain.service;

import de.syp.domain.repository.ModelRepository;
import de.syp.infrastructure.persistence.entity.ModelEntity;
import de.syp.spec.dto.Model;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.List;

/**
 * Service-Klasse für die Verwaltung von Modellen.
 * <p>
 * Dieser Service kapselt die Geschäftslogik für {@link Model}-Objekte und fungiert als
 * Mittler zwischen der API-Schicht (DTOs) und der Persistenzschicht (Entities).
 * Er kümmert sich um die Konvertierung zwischen {@link Model} (DTO) und {@link ModelEntity}.
 * </p>
 */
@ApplicationScoped
public class ModelService {
    private final ModelRepository modelRepository;

    /**
     * Konstruktor für Dependency Injection.
     *
     * @param modelRepository Das Repository für den Datenbankzugriff auf Modelle.
     */
    @Inject
    public ModelService(final ModelRepository modelRepository){
        this.modelRepository = modelRepository;
    }

    /**
     * Ruft eine Liste aller Modelle ab, optional gefiltert nach Namen.
     * Die gefundenen Entities werden in DTOs umgewandelt.
     *
     * @param name Der Name, nach dem gefiltert werden soll (kann null sein).
     * @return Eine Liste von {@link Model} DTOs.
     */
    public List<Model> listAllModels(String name){
        return modelRepository
                .listAllModels(name)
                .stream()
                .map(this::convertEntityToDTO)
                .toList();
    }

    /**
     * Sucht ein Modell anhand seiner ID.
     *
     * @param id Die ID des gesuchten Modells.
     * @return Das gefundene {@link Model} DTO oder {@code null}, wenn kein Eintrag gefunden wurde.
     */
    public Model findModelById(Integer id){

        ModelEntity modelEntity = modelRepository.findModelById(id);

        if(modelEntity == null)
            return null;

        return convertEntityToDTO(modelEntity);
    }

    /**
     * Erstellt ein neues Modell.
     * Diese Methode läuft in einer Transaktion.
     *
     * @param model Das DTO mit den Daten für das neue Modell.
     * @return Das erstellte {@link Model} DTO (inklusive generierter ID) oder {@code null},
     * wenn die Eingabe ungültig war oder das Speichern fehlschlug.
     */
    @Transactional
    public Model createModel(Model model){

        if(model == null)
            return null;

        ModelEntity modelEntity = modelRepository.createModel(convertDTOToEntity(model));

        if(modelEntity == null)
            return null;

        return convertEntityToDTO(modelEntity);
    }

    /**
     * Aktualisiert ein bestehendes Modell.
     * Diese Methode läuft in einer Transaktion.
     * Es wird geprüft, ob die ID im Pfad mit der ID im Objekt übereinstimmt.
     *
     * @param id    Die ID des zu aktualisierenden Modells.
     * @param model Das DTO mit den neuen Daten.
     * @return Das aktualisierte {@link Model} DTO oder {@code null}, wenn IDs nicht übereinstimmen
     * oder das Update im Repository fehlschlug.
     */
    @Transactional
    public Model updateModel(Integer id, Model model){

        if(model == null || !model.getId().equals(id))
            return null;

        ModelEntity modelEntity = modelRepository.updateModel(convertDTOToEntity(model));

        if(modelEntity == null)
            return null;

        return convertEntityToDTO(modelEntity);
    }

    /**
     * Löscht ein Modell anhand seiner ID.
     * Diese Methode läuft in einer Transaktion.
     *
     * @param id Die ID des zu löschenden Modells.
     * @return {@code true}, wenn das Löschen erfolgreich war, sonst {@code false}.
     */
    @Transactional
    public boolean deleteModel(Integer id){
        return modelRepository.deleteModel(id);
    }

    /**
     * Hilfsmethode zur Konvertierung einer Datenbank-Entity in ein DTO.
     *
     * @param modelEntity Die Quell-Entity.
     * @return Das resultierende DTO.
     */
    private Model convertEntityToDTO(final ModelEntity modelEntity){

        Model model = new Model();
        model.setId(modelEntity.getId());
        model.setName(modelEntity.getName());

        return model;
    }

    /**
     * Hilfsmethode zur Konvertierung eines DTOs in eine Datenbank-Entity.
     *
     * @param model Das Quell-DTO.
     * @return Die resultierende Entity.
     */
    private ModelEntity convertDTOToEntity(final Model model){

        ModelEntity modelEntity = new ModelEntity();
        modelEntity.setId(model.getId());
        modelEntity.setName(model.getName());

        return modelEntity;
    }
}