package Domini;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Pregunta que permet seleccionar múltiples opcions dins d'un rang.
 */
public class PreguntaSeleccioMultiple extends Pregunta {
    private final List<String> opcions;
    private int minOpcions;
    private int maxOpcions;

    /**
     * Crea una pregunta on es poden seleccionar diverses opcions.
     */
    public PreguntaSeleccioMultiple(
            String id,
            String enunciat,
            boolean obligatoria,
            List<String> opcions,
            int minOpcions,
            int maxOpcions) {
        super(id, enunciat, obligatoria);
        if (opcions == null || opcions.isEmpty()) {
            throw new IllegalArgumentException("Cal definir opcions");
        }
        this.opcions = new ArrayList<>();
        opcions.forEach(this::afegirOpcio);
        definirLimits(minOpcions, maxOpcions);
    }

    /**
     * @return llista immutable d'opcions disponibles
     */
    public List<String> getOpcions() {
        return Collections.unmodifiableList(opcions);
    }

    /**
     * @return mínim d'opcions seleccionables
     */
    public int getMinOpcions() {
        return minOpcions;
    }

    /**
     * @return màxim d'opcions seleccionables
     */
    public int getMaxOpcions() {
        return maxOpcions;
    }

    /**
     * Defineix nous límits de selecció.
     */
    public void definirLimits(int min, int max) {
        if (min < 0 || max < 1 || min > max) {
            throw new IllegalArgumentException("Els límits indicats no són coherents");
        }
        if (max > opcions.size()) {
            throw new IllegalArgumentException("El màxim no pot superar el nombre d'opcions");
        }
        this.minOpcions = min;
        this.maxOpcions = max;
    }

    /**
     * Afegeix una nova opció a la pregunta mantenint la unicitat.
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
     * Elimina una opció existent i reajusta els límits si cal.
     */
    public void eliminarOpcio(String opcio) {
        if (opcio == null || opcio.isBlank()) {
            throw new IllegalArgumentException("Cal indicar una opció vàlida");
        }
        if (!opcions.remove(opcio.trim())) {
            throw new IllegalArgumentException("No existeix l'opció indicada");
        }
        reajustarLimits();
    }

    /**
     * Substitueix totes les opcions actuals per una nova llista.
     */
    public void substituirOpcions(List<String> novesOpcions) {
        if (novesOpcions == null || novesOpcions.isEmpty()) {
            throw new IllegalArgumentException("Cal definir opcions");
        }
        opcions.clear();
        novesOpcions.forEach(this::afegirOpcio);
        reajustarLimits();
    }

    /**
     * Reordena una opció movent-la de l'índex origen al destí.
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
     * Recalcula min i max tenint en compte el nombre actual d'opcions.
     */
    private void reajustarLimits() {
        if (opcions.isEmpty()) {
            throw new IllegalStateException("Cal mantenir almenys una opció");
        }
        int nouMin = Math.min(minOpcions, opcions.size());
        int nouMax = Math.min(Math.max(nouMin, maxOpcions), opcions.size());
        definirLimits(nouMin, nouMax);
    }

    @Override
    /**
     * Valida que les opcions seleccionades compleixin els límits i existeixin.
     */
    public void validarRespostaPregunta(RespostaPregunta resposta) {
        validarRespostaBasica(resposta, RespostaSeleccioMultiple.class);
        RespostaSeleccioMultiple respostaMultiple = (RespostaSeleccioMultiple) resposta;
        int seleccionades = respostaMultiple.getOpcionsMarcades().size();
        if (seleccionades == 0 && isObligatoria()) {
            throw new IllegalArgumentException("Cal seleccionar almenys una opció");
        }
        if (seleccionades < minOpcions || seleccionades > maxOpcions) {
            throw new IllegalArgumentException("El nombre d'opcions seleccionades no és vàlid");
        }
        boolean totesValides = respostaMultiple.getOpcionsMarcades().stream()
                .allMatch(opcions::contains);
        if (!totesValides) {
            throw new IllegalArgumentException("S'ha triat una opció no permesa");
        }
    }

    @Override
    /**
     * Utilitza la distància basada en la similitud de Jaccard entre conjunts.
     */
    protected double calcularDistanciaInterna(RespostaPregunta respostaA, RespostaPregunta respostaB) {
        RespostaSeleccioMultiple primera = (RespostaSeleccioMultiple) respostaA;
        RespostaSeleccioMultiple segona = (RespostaSeleccioMultiple) respostaB;
        Set<String> opcionsA = primera.getOpcionsMarcades();
        Set<String> opcionsB = segona.getOpcionsMarcades();
        if (opcionsA.isEmpty() && opcionsB.isEmpty()) {
            return 0d;
        }
        Set<String> unio = new HashSet<>(opcionsA);
        unio.addAll(opcionsB);
        if (unio.isEmpty()) {
            return 0d;
        }
        Set<String> interseccio = new HashSet<>(opcionsA);
        interseccio.retainAll(opcionsB);
        double jaccard = (double) interseccio.size() / unio.size();
        return 1d - jaccard;
    }
}
