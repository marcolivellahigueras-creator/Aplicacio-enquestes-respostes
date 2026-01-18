package Domini;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Representa una enquesta formada per diferents preguntes.
 */
public class Enquesta {
    private final String id;
    private String titol;
    private String descripcio;
    private final Map<String, Pregunta> preguntes;

    /**
     * Crea una enquesta amb les dades bàsiques.
     */
    public Enquesta(String id, String titol, String descripcio) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("L'identificador de l'enquesta és obligatori");
        }
        this.id = id.trim();
        setTitol(titol);
        setDescripcio(descripcio);
        this.preguntes = new LinkedHashMap<>();
    }

    /**
     * @return identificador immutable de l'enquesta
     */
    public String getId() {
        return id;
    }

    /**
     * @return títol visible de l'enquesta
     */
    public String getTitol() {
        return titol;
    }

    /** Longitud màxima del títol de l'enquesta. */
    private static final int MAX_TITOL = 100;

    /**
     * Actualitza el títol assegurant coherència i límit de longitud.
     * @param titol nou títol (màxim 100 caràcters)
     * @throws IllegalArgumentException si el títol és buit o supera el límit
     */
    public void setTitol(String titol) {
        if (titol == null || titol.isBlank()) {
            throw new IllegalArgumentException("El títol és obligatori");
        }
        String titolNet = titol.trim();
        if (titolNet.length() > MAX_TITOL) {
            throw new IllegalArgumentException(
                "El títol no pot superar els " + MAX_TITOL + " caràcters (actual: " + titolNet.length() + ")");
        }
        this.titol = titolNet;
    }

    /**
     * @return descripció de l'enquesta
     */
    public String getDescripcio() {
        return descripcio;
    }

    /**
     * Modifica la descripció mostrada als participants.
     */
    public void setDescripcio(String descripcio) {
        if (descripcio == null) {
            throw new IllegalArgumentException("La descripció no pot ser nul·la");
        }
        this.descripcio = descripcio.trim();
    }

    /**
     * Retorna una vista immutable de les preguntes en l'ordre actual.
     */
    public List<Pregunta> getPreguntes() {
        return Collections.unmodifiableList(new ArrayList<>(preguntes.values()));
    }

    /**
     * Afegeix una nova pregunta al final del qüestionari.
     */
    public void afegirPregunta(Pregunta pregunta) {
        Objects.requireNonNull(pregunta, "La pregunta és obligatòria");
        if (preguntes.containsKey(pregunta.getId())) {
            throw new IllegalArgumentException("Ja existeix una pregunta amb id " + pregunta.getId());
        }
        preguntes.put(pregunta.getId(), pregunta);
    }

    /**
     * Elimina una pregunta pel seu identificador.
     */
    public void eliminarPregunta(String idPregunta) {
        if (preguntes.remove(idPregunta) == null) {
            throw new IllegalArgumentException("No existeix cap pregunta amb id " + idPregunta);
        }
    }

    /**
     * Recupera una pregunta existent o llança una excepció si no es troba.
     */
    public Pregunta obtenirPregunta(String idPregunta) {
        Pregunta pregunta = preguntes.get(idPregunta);
        if (pregunta == null) {
            throw new IllegalArgumentException("No existeix la pregunta amb id " + idPregunta);
        }
        return pregunta;
    }

    /**
     * Substitueix el contingut d'una pregunta existent per una nova versió.
     */
    public void modificarPregunta(Pregunta preguntaModificada) {
        Objects.requireNonNull(preguntaModificada, "Cal proporcionar la pregunta modificada");
        if (!preguntes.containsKey(preguntaModificada.getId())) {
            throw new IllegalArgumentException("La pregunta amb id " + preguntaModificada.getId() + " no existeix");
        }
        preguntes.put(preguntaModificada.getId(), preguntaModificada);
    }

    /**
     * Reubica una pregunta dins de l'ordre de presentació.
     */
    public void mourePregunta(String idPregunta, int novaPosicio) {
        List<Pregunta> llistat = new ArrayList<>(preguntes.values());
        if (llistat.isEmpty()) {
            throw new IllegalStateException("No hi ha preguntes per reordenar");
        }
        if (novaPosicio < 0 || novaPosicio >= llistat.size()) {
            throw new IllegalArgumentException("La posició indicada no és vàlida");
        }
        int indexActual = -1;
        for (int i = 0; i < llistat.size(); i++) {
            if (llistat.get(i).getId().equals(idPregunta)) {
                indexActual = i;
                break;
            }
        }
        if (indexActual < 0) {
            throw new IllegalArgumentException("No existeix la pregunta amb id " + idPregunta);
        }
        Pregunta seleccionada = llistat.remove(indexActual);
        llistat.add(novaPosicio, seleccionada);
        preguntes.clear();
        for (Pregunta pregunta : llistat) {
            preguntes.put(pregunta.getId(), pregunta);
        }
    }
}
