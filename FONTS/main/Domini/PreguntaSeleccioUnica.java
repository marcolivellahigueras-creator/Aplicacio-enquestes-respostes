package Domini;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pregunta que obliga a escollir una sola opció.
 */
public class PreguntaSeleccioUnica extends Pregunta {
    private final List<String> opcions;
    private boolean ordenada;

    /**
     * Construeix una pregunta d'opció única no ordenada.
     */
    public PreguntaSeleccioUnica(String id, String enunciat, boolean obligatoria, List<String> opcions) {
        this(id, enunciat, obligatoria, opcions, false);
    }

    /**
     * Construeix una pregunta d'opció única indicant si l'ordre té importància.
     */
    public PreguntaSeleccioUnica(
            String id,
            String enunciat,
            boolean obligatoria,
            List<String> opcions,
            boolean ordenada) {
        super(id, enunciat, obligatoria);
        if (opcions == null || opcions.isEmpty()) {
            throw new IllegalArgumentException("Cal definir almenys una opció");
        }
        this.opcions = new ArrayList<>();
        opcions.forEach(this::afegirOpcio);
        this.ordenada = ordenada;
    }

    /**
     * @return llista immutable d'opcions disponibles
     */
    public List<String> getOpcions() {
        return Collections.unmodifiableList(opcions);
    }

    /**
     * Afegeix una nova opció assegurant unicitat i no buidor.
     */
    public void afegirOpcio(String opcio) {
        if (opcio == null || opcio.isBlank()) {
            throw new IllegalArgumentException("L'opció no pot ser buida");
        }
        String neta = opcio.trim();
        if (opcions.contains(neta)) {
            throw new IllegalArgumentException("L'opció ja existeix");
        }
        opcions.add(neta);
    }

    /**
     * Elimina una opció existent mantenint almenys una opció disponible.
     */
    public void eliminarOpcio(String opcio) {
        if (opcions.size() <= 1) {
            throw new IllegalStateException("La pregunta ha de tenir almenys una opció");
        }
        if (opcio == null || opcio.isBlank()) {
            throw new IllegalArgumentException("Cal indicar una opció vàlida");
        }
        if (!opcions.remove(opcio.trim())) {
            throw new IllegalArgumentException("No existeix l'opció indicada");
        }
    }

    /**
     * Substitueix totes les opcions per un nou conjunt.
     */
    public void substituirOpcions(List<String> novesOpcions) {
        if (novesOpcions == null || novesOpcions.isEmpty()) {
            throw new IllegalArgumentException("Cal definir almenys una opció");
        }
        opcions.clear();
        novesOpcions.forEach(this::afegirOpcio);
    }

    /**
     * Reordena una opció movent-la a una nova posició.
     */
    public void moureOpcio(int origen, int desti) {
        if (origen < 0 || origen >= opcions.size() || desti < 0 || desti >= opcions.size()) {
            throw new IllegalArgumentException("Les posicions indicades no són vàlides");
        }
        if (origen == desti) {
            return;
        }
        String opcio = opcions.remove(origen);
        opcions.add(desti, opcio);
    }

    /**
     * Valida que la resposta contingui una única opció permesa.
     */
    @Override
    public void validarRespostaPregunta(RespostaPregunta resposta) {
        validarRespostaBasica(resposta, RespostaSeleccioUnica.class);
        RespostaSeleccioUnica respostaUnica = (RespostaSeleccioUnica) resposta;
        if (respostaUnica.esBuida()) {
            if (isObligatoria()) {
                throw new IllegalArgumentException("Cal seleccionar una opció");
            }
            return;
        }
        if (!opcions.contains(respostaUnica.getOpcioMarcada())) {
            throw new IllegalArgumentException("L'opció seleccionada no és vàlida");
        }
    }

    /**
     * @return {@code true} si l'ordre de les opcions influeix en la distància
     */
    public boolean esOrdenada() {
        return ordenada;
    }

    /**
     * Habilita o deshabilita la ponderació per ordre.
     */
    public void setOrdenada(boolean ordenada) {
        this.ordenada = ordenada;
    }

    /**
     * Calcula distància discreta (no ordenada) o normalitzada segons la posició.
     */
    @Override
    protected double calcularDistanciaInterna(RespostaPregunta respostaA, RespostaPregunta respostaB) {
        RespostaSeleccioUnica primera = (RespostaSeleccioUnica) respostaA;
        RespostaSeleccioUnica segona = (RespostaSeleccioUnica) respostaB;
        if (!ordenada) {
            String opcioA = primera.getOpcioMarcada();
            String opcioB = segona.getOpcioMarcada();
            if (opcioA == null && opcioB == null) {
                return 0d;
            }
            if (opcioA == null || opcioB == null) {
                return 1d;
            }
            return opcioA.equals(opcioB) ? 0d : 1d;
        }
        if (opcions.size() <= 1) {
            return 0d;
        }
        int indexA = opcions.indexOf(primera.getOpcioMarcada());
        int indexB = opcions.indexOf(segona.getOpcioMarcada());
        if (indexA < 0 || indexB < 0) {
            return 1d;
        }
        int denominador = Math.max(1, opcions.size() - 1);
        return Math.abs(indexA - indexB) / (double) denominador;
    }
}
