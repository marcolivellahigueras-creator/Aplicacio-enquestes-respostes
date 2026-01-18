package Domini;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Resposta completa d'un usuari a una enquesta.
 */
public class RespostaEnquesta {
    private final String id;
    private final Enquesta enquesta;
    private final Map<String, RespostaPregunta> respostes;

    /**
     * Crea una resposta d'enquesta totalment buida associada a una enquesta.
     */
    public RespostaEnquesta(String id, Enquesta enquesta) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("L'identificador de la resposta és obligatori");
        }
        this.id = id.trim();
        this.enquesta = Objects.requireNonNull(enquesta, "L'enquesta associada és obligatòria");
        this.respostes = new LinkedHashMap<>();
    }

    /**
     * @return identificador de la resposta
     */
    public String getId() {
        return id;
    }

    /**
     * @return enquesta a la qual correspon aquesta resposta
     */
    public Enquesta getEnquesta() {
        return enquesta;
    }

    /**
     * Proporciona totes les respostes per pregunta en format immutable.
     */
    public Map<String, RespostaPregunta> getRespostes() {
        return Collections.unmodifiableMap(respostes);
    }

    /**
     * Desa una resposta individual validant-la segons la pregunta d'origen.
     */
    public void afegirResposta(RespostaPregunta resposta) {
        Objects.requireNonNull(resposta, "La resposta no pot ser nul·la");
        Pregunta pregunta = obtenirPreguntaAssociada(resposta.getIdPregunta());
        pregunta.validarRespostaPregunta(resposta);
        respostes.put(resposta.getIdPregunta(), resposta);
    }

    /**
     * Recupera la resposta d'una pregunta concreta.
     */
    public RespostaPregunta obtenirResposta(String idPregunta) {
        return respostes.get(idPregunta);
    }

    /**
     * Elimina la resposta d'una pregunta en cas que existeixi.
     */
    public void eliminarResposta(String idPregunta) {
        respostes.remove(idPregunta);
    }

    /**
     * Verifica que totes les preguntes obligatòries tinguin resposta vàlida.
     */
    public void validarRespostaEnquesta() {
        enquesta.getPreguntes().forEach(pregunta -> {
            RespostaPregunta resposta = respostes.get(pregunta.getId());
            if (resposta == null) {
                if (pregunta.isObligatoria()) {
                    throw new IllegalStateException(
                            "Falta la resposta obligatòria per a la pregunta " + pregunta.getId());
                }
            } else {
                pregunta.validarRespostaPregunta(resposta);
            }
        });
    }

    /**
     * Calcula la distància ponderada entre dues respostes d'una mateixa enquesta.
     */
    public double calcularDistancia(RespostaEnquesta altra) {
        if (!enquesta.getId().equals(altra.enquesta.getId())) {
            throw new IllegalArgumentException("No es poden comparar respostes de diferents enquestes");
        }
        double sumaPesada = 0d;
        double sumaPesos = 0d;
        for (Pregunta pregunta : enquesta.getPreguntes()) {
            RespostaPregunta respostaActual = respostes.get(pregunta.getId());
            RespostaPregunta respostaAltra = altra.respostes.get(pregunta.getId());
            double pes = pregunta.getPes();
            if (pes <= 0d) {
                continue;
            }
            double distanciaLocal = pregunta.calcularDistancia(respostaActual, respostaAltra);
            sumaPesada += pes * distanciaLocal;
            sumaPesos += pes;
        }
        return sumaPesos == 0d ? 0d : sumaPesada / sumaPesos;
    }

    private Pregunta obtenirPreguntaAssociada(String idPregunta) {
        return enquesta.obtenirPregunta(idPregunta);
    }
}
