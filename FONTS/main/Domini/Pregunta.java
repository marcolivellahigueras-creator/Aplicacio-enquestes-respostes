package Domini;

import java.util.Objects;

/**
 * Classe abstracta que representa una pregunta genèrica de l'enquesta.
 */
public abstract class Pregunta {
    private final String id;
    private String enunciat;
    private boolean obligatoria;
    private double pes;

    /**
     * Constructor comú a qualsevol pregunta.
     */
    protected Pregunta(String id, String enunciat, boolean obligatoria) {
        this.id = validarId(id);
        this.enunciat = validarString(enunciat, "L'enunciat no pot ser nul ni buit");
        this.obligatoria = obligatoria;
        this.pes = 1d;
    }

    /**
     * @return identificador immutable de la pregunta
     */
    public String getId() {
        return id;
    }

    /**
     * @return text que es mostra a l'usuari
     */
    public String getEnunciat() {
        return enunciat;
    }

    /**
     * Defineix el text de la pregunta validant que no sigui buit.
     */
    public void setEnunciat(String enunciat) {
        this.enunciat = validarString(enunciat, "L'enunciat no pot ser nul ni buit");
    }

    /**
     * @return {@code true} si la pregunta és obligatòria
     */
    public boolean isObligatoria() {
        return obligatoria;
    }

    /**
     * Marca si l'usuari està obligat a respondre.
     */
    public void setObligatoria(boolean obligatoria) {
        this.obligatoria = obligatoria;
    }

    /**
     * @return pes utilitzat per ponderar la pregunta en càlculs de distància
     */
    public double getPes() {
        return pes;
    }

    /**
     * Actualitza el pes assegurant que estigui dins l'interval [0,1].
     */
    public void setPes(double pes) {
        if (pes < 0d || pes > 1d) {
            throw new IllegalArgumentException("El pes ha d'estar en l'interval [0,1]");
        }
        this.pes = pes;
    }

    /**
     * Comprova que la resposta tingui el tipus i identificador esperats abans de
     * validar condicions específiques.
     */
    protected void validarRespostaBasica(RespostaPregunta resposta, Class<?> tipusEsperat) {
        Objects.requireNonNull(resposta, "La resposta no pot ser nul·la");
        if (!id.equals(resposta.getIdPregunta())) {
            throw new IllegalArgumentException("La resposta no correspon a aquesta pregunta: " + id);
        }
        if (!tipusEsperat.isInstance(resposta)) {
            throw new IllegalArgumentException(
                    "S'esperava una resposta de tipus " + tipusEsperat.getSimpleName());
        }
    }

    protected String validarId(String value) {
        return validarString(value, "L'identificador no pot ser nul ni buit");
    }

    /**
     * Assegura que una cadena no sigui buida ni nul·la, retornant-la neta.
     */
    protected String validarString(String value, String missatge) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(missatge);
        }
        return value.trim();
    }

    /**
     * Calcula la distància entre dues respostes d'aquesta pregunta.
     */
    public final double calcularDistancia(RespostaPregunta respostaA, RespostaPregunta respostaB) {
        if (respostaA == null && respostaB == null) {
            return 0d;
        }
        if (respostaA == null || respostaB == null) {
            return 1d;
        }
        validarRespostaPregunta(respostaA);
        validarRespostaPregunta(respostaB);
        return calcularDistanciaInterna(respostaA, respostaB);
    }

    /**
     * Valida que una resposta concreta és vàlida per aquesta pregunta.
     */
    public abstract void validarRespostaPregunta(RespostaPregunta resposta);

    /**
     * Calcula la distància local específica del tipus de la pregunta.
     */
    protected abstract double calcularDistanciaInterna(RespostaPregunta respostaA, RespostaPregunta respostaB);
}
