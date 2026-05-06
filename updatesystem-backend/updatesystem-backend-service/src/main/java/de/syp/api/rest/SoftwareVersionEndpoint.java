package de.syp.api.rest;

import de.syp.domain.service.SoftwareVersionService;
import de.syp.spec.api.SoftwareVersionApi;
import de.syp.spec.dto.SoftwareVersion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import java.net.URI;

/**
 * REST-Endpoint Implementierung für die Verwaltung von Softwareversionen.
 * <p>
 * Diese Klasse implementiert die generierte Schnittstelle {@link SoftwareVersionApi}.
 * Sie nimmt HTTP-Anfragen entgegen, leitet sie an den {@link SoftwareVersionService} weiter
 * und transformiert die Ergebnisse in standardkonforme HTTP-Antworten.
 * </p>
 */
@ApplicationScoped
public class SoftwareVersionEndpoint implements SoftwareVersionApi {

    private final SoftwareVersionService softwareVersionService;

    /**
     * Konstruktor für Dependency Injection.
     *
     * @param softwareVersionService Der Service für die Geschäftslogik der Softwareversionen.
     */
    @Inject
    public SoftwareVersionEndpoint(final SoftwareVersionService softwareVersionService) {
        this.softwareVersionService = softwareVersionService;
    }

    /**
     * Ruft eine Liste von Softwareversionen ab.
     * <p>
     * Die Liste kann optional nach Modell, Hauptversion und Kanal gefiltert werden.
     * </p>
     *
     * @param modelId Die ID des Modells (Pflichtfeld laut Pfad).
     * @param major   Filter für die Hauptversionsnummer (optional).
     * @param channel Filter für den Release-Kanal (optional).
     * @return Eine {@link Response} mit Status 200 OK und der Liste der Versionen im Body.
     */
    @Override
    public Response listSoftwareVersions(Integer modelId, Integer major, String channel) {
        return Response
                .ok(softwareVersionService.listAllSoftwareVersions(modelId, major, channel))
                .build();
    }

    /**
     * Ruft eine spezifische Softwareversion anhand der Build-Nummer ab.
     *
     * @param modelId Die ID des Modells.
     * @param buildNr Die Build-Nummer der gesuchten Version.
     * @return Eine {@link Response}:
     * <ul>
     * <li>200 OK: Mit dem SoftwareVersion-Objekt im Body.</li>
     * <li>404 Not Found: Wenn die Version nicht existiert oder nicht zum Modell gehört.</li>
     * </ul>
     */
    @Override
    public Response getSoftwareVersionById(Integer modelId, Integer buildNr) {

        SoftwareVersion softwareVersion = softwareVersionService.findSoftwareVersionById(modelId, buildNr);

        if(softwareVersion == null)
            return Response
                    .status(Response.Status.NOT_FOUND)
                    .build();

        return Response
                .ok(softwareVersion)
                .build();
    }

    /**
     * Erstellt eine neue Softwareversion für ein Modell.
     *
     * @param modelId         Die ID des Modells.
     * @param softwareVersion Das DTO mit den Daten der neuen Version.
     * @return Eine {@link Response}:
     * <ul>
     * <li>201 Created: Wenn erfolgreich erstellt (inkl. Location-Header und JSON-Body).</li>
     * <li>400 Bad Request: Wenn die Validierung fehlschlägt (z.B. falsche Modell-ID).</li>
     * </ul>
     */
    @Override
    public Response createSoftwareVersion(Integer modelId, SoftwareVersion softwareVersion) {

        SoftwareVersion softwareVersionCreated = softwareVersionService.createSoftwareVersion(modelId, softwareVersion);

        if(softwareVersionCreated == null)
            return Response
                    .status(Response.Status.BAD_REQUEST)
                    .build();

        return Response
                .created(URI.create("/models/" + modelId + "/software-versions/" + softwareVersionCreated.getBuildNr()))
                .entity(softwareVersionCreated)
                .build();
    }

    /**
     * Aktualisiert eine bestehende Softwareversion.
     * <p>
     * Prüft die Konsistenz der IDs im Pfad und im Body.
     * </p>
     *
     * @param modelId         Die ID des Modells aus dem Pfad.
     * @param buildNr         Die Build-Nummer aus dem Pfad.
     * @param softwareVersion Das DTO mit den aktualisierten Daten.
     * @return Eine {@link Response}:
     * <ul>
     * <li>200 OK: Mit der aktualisierten Version im Body.</li>
     * <li>400 Bad Request: Wenn IDs im Pfad und Body nicht übereinstimmen oder Input ungültig ist.</li>
     * <li>404 Not Found: Wenn die zu aktualisierende Version nicht existiert.</li>
     * </ul>
     */
    @Override
    public Response updateSoftwareVersion(Integer modelId, Integer buildNr, SoftwareVersion softwareVersion) {

        SoftwareVersion softwareVersionUpdated = softwareVersionService.updateSoftwareVersion(modelId, buildNr, softwareVersion);

        if(softwareVersion == null || softwareVersion.getModel() == null)
            return Response
                    .status(Response.Status.BAD_REQUEST)
                    .build();

        if(!softwareVersion.getModel().getId().equals(modelId) || !softwareVersion.getBuildNr().equals(buildNr))
            return Response
                    .status(Response.Status.BAD_REQUEST)
                    .build();

        if(softwareVersionUpdated == null)
            return Response
                    .status(Response.Status.NOT_FOUND)
                    .build();

        return Response
                .ok(softwareVersionUpdated)
                .build();
    }

    /**
     * Löscht eine Softwareversion.
     *
     * @param modelId Die ID des Modells.
     * @param buildNr Die Build-Nummer der zu löschenden Version.
     * @return Eine {@link Response}:
     * <ul>
     * <li>204 No Content: Wenn das Löschen erfolgreich war.</li>
     * <li>404 Not Found: Wenn die Version nicht gefunden wurde oder nicht gelöscht werden konnte (z.B. wegen Abhängigkeiten).</li>
     * </ul>
     */
    @Override
    public Response deleteSoftwareVersion(Integer modelId, Integer buildNr) {

        if(softwareVersionService.deleteSoftwareVersion(modelId, buildNr))
            return Response
                    .noContent()
                    .build();

        return Response
                .status(Response.Status.NOT_FOUND)
                .build();
    }
}