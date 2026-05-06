package de.syp.api.rest;

import de.syp.domain.service.ModelService;
import de.syp.spec.api.ModelApi;
import de.syp.spec.dto.Model;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import java.net.URI;

/**
 * REST-Endpoint Implementierung für die Verwaltung von Modellen.
 * <p>
 * Diese Klasse implementiert die generierte Schnittstelle {@link ModelApi} und
 * übersetzt HTTP-Anfragen in Aufrufe an den {@link ModelService}.
 * Sie kümmert sich um die Erstellung der korrekten HTTP-Antworten (Statuscodes, Header, Body).
 * </p>
 */
@ApplicationScoped
public class ModelEndpoint implements ModelApi {

    private final ModelService modelService;

    /**
     * Konstruktor für Dependency Injection.
     *
     * @param modelService Der Business-Service für Modell-Operationen.
     */
    @Inject
    public ModelEndpoint(final ModelService modelService){
        this.modelService = modelService;
    }

    /**
     * Erstellt ein neues Modell.
     *
     * @param model Das DTO mit den Daten des zu erstellenden Modells.
     * @return Eine {@link Response}:
     * <ul>
     * <li>201 Created: Wenn das Modell erfolgreich erstellt wurde (inkl. Location-Header und JSON-Body).</li>
     * <li>400 Bad Request: Wenn die Erstellung fehlschlug (z.B. Validierungsfehler).</li>
     * </ul>
     */
    @Override
    public Response createModel(Model model) {

        Model modelCreated = modelService.createModel(model);

        if(modelCreated == null)
            return Response
                    .status(Response.Status.BAD_REQUEST)
                    .build();

        return Response
                .created(URI.create("/models/" + modelCreated.getId()))
                .entity(modelCreated)
                .build();
    }

    /**
     * Löscht ein Modell anhand seiner ID.
     *
     * @param id Die ID des zu löschenden Modells.
     * @return Eine {@link Response}:
     * <ul>
     * <li>204 No Content: Wenn das Löschen erfolgreich war.</li>
     * <li>404 Not Found: Wenn kein Modell mit der ID gefunden wurde oder Abhängigkeiten das Löschen verhindern.</li>
     * </ul>
     */
    @Override
    public Response deleteModel(Integer id) {

        if(modelService.deleteModel(id))
            return Response
                    .noContent()
                    .build();

        return Response
                .status(Response.Status.NOT_FOUND)
                .build();
    }

    /**
     * Ruft ein einzelnes Modell anhand seiner ID ab.
     *
     * @param id Die ID des gesuchten Modells.
     * @return Eine {@link Response}:
     * <ul>
     * <li>200 OK: Mit dem Modell im Body, wenn es gefunden wurde.</li>
     * <li>404 Not Found: Wenn das Modell nicht existiert.</li>
     * </ul>
     */
    @Override
    public Response getModelById(Integer id) {

        Model model = modelService.findModelById(id);

        if(model == null)
            return Response
                    .status(Response.Status.NOT_FOUND)
                    .build();

        return Response
                .ok(model)
                .build();
    }

    /**
     * Ruft eine Liste von Modellen ab.
     *
     * @param name Optionaler Filter für den Namen des Modells.
     * @return Eine {@link Response} mit Status 200 OK und der Liste der Modelle im Body.
     */
    @Override
    public Response listModels(String name) {
        return Response
                .ok(modelService.listAllModels(name))
                .build();
    }

    /**
     * Aktualisiert ein bestehendes Modell.
     *
     * @param id    Die ID des zu aktualisierenden Modells (aus dem Pfad).
     * @param model Das DTO mit den neuen Daten.
     * @return Eine {@link Response}:
     * <ul>
     * <li>200 OK: Mit dem aktualisierten Modell im Body.</li>
     * <li>404 Not Found: Wenn das Update fehlschlug (z.B. ID mismatch oder Modell existiert nicht).</li>
     * </ul>
     */
    @Override
    public Response updateModel(Integer id, Model model) {

        Model modelUpdated = modelService.updateModel(id, model);

        if(modelUpdated == null)
            return Response
                    .status(Response.Status.NOT_FOUND)
                    .build();

        return Response
                .ok(modelUpdated)
                .build();
    }
}