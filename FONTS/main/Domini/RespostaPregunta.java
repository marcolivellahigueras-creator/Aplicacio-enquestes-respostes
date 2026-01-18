package Domini;

import java.util.Objects;

/**
 * Classe abstracta que encapsula una resposta genèrica a una pregunta.
 */
public abstract class RespostaPregunta {
    private final String idPregunta;

    /**
     * Constructor comú que valida l'identificador de la pregunta.
     */
    protected RespostaPregunta(String idPregunta) {
        if (idPregunta == null || idPregunta.isBlank()) {
            throw new IllegalArgumentException("L'identificador de la pregunta és obligatori");
        }
        this.idPregunta = idPregunta.trim();
    }

    /**
     * @return identificador de la pregunta associada
     */
    public String getIdPregunta() {
        return idPregunta;
    }

    /**
     * Indica si la resposta s'ha deixat buida.
     */
    public boolean esBuida() {
        return false;
    }

    /**
     * Verifica que dues respostes pertanyin a la mateixa pregunta i tinguin el
     * tipus esperat.
     */
    protected void comprovarTipus(RespostaPregunta altra, Class<?> tipusEsperat) {
        Objects.requireNonNull(altra, "La resposta de comparació no pot ser nul·la");
        if (!tipusEsperat.isInstance(altra)) {
            throw new IllegalArgumentException(
                    "Les respostes són de tipus incompatibles: " + tipusEsperat.getSimpleName());
        }
        if (!idPregunta.equals(altra.idPregunta)) {
            throw new IllegalArgumentException("Les respostes corresponen a preguntes diferents");
        }
    }

}
