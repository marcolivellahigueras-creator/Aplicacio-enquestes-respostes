package Domini;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Classe abstracta que encapsula el flux general d'un clustering.
 */
public abstract class Clustering {
    /** Respostes sobre les quals s'aplica el clustering. */
    protected final List<RespostaEnquesta> dades;
    /** Nombre de clusters a generar. */
    protected final int k;
    /** Límit d'iteracions per evitar bucles infinits. */
    protected final int maxIteracions;
    /** Llindar de moviment acceptable per considerar convergència. */
    protected final double tolerancia;
    /** Col·lecció de centroides actuals. */
    protected final List<Centroide> centroides;
    /** Assignacions de respostes per a cada cluster. */
    protected final Map<Integer, List<RespostaEnquesta>> clusters;
    /** Font d'aleatorietat per a inicialitzacions. */
    protected final Random random;

    /**
     * Constructor base per a qualsevol estratègia de clustering.
     *
     * @param dades respostes sobre les quals operar
     * @param k nombre de clusters desitjat
     * @param maxIteracions límit d'iteracions per evitar bucles infinits
     * @param tolerancia llindar que indica quan el model es considera convergit
     */
    protected Clustering(List<RespostaEnquesta> dades, int k, int maxIteracions, double tolerancia) {
        if (dades == null || dades.isEmpty()) {
            throw new IllegalArgumentException("Cal proporcionar dades per al clustering");
        }
        this.dades = new ArrayList<>(dades);
        this.k = k;
        this.maxIteracions = maxIteracions;
        this.tolerancia = tolerancia;
        this.centroides = new ArrayList<>();
        this.clusters = new HashMap<>();
        this.random = new Random();
        validarParametres();
    }

    private void validarParametres() {
        if (k <= 0) {
            throw new IllegalArgumentException(
                    "El nombre de clústers ha de ser positiu (rebut: " + k + ")");
        }
        if (k > dades.size()) {
            throw new IllegalArgumentException(
                    "El nombre de clústers (" + k + ") no pot ser major que el nombre de respostes (" + dades.size() + ")");
        }
        if (maxIteracions <= 0) {
            throw new IllegalArgumentException("El nombre màxim d'iteracions ha de ser positiu");
        }
        if (tolerancia < 0) {
            throw new IllegalArgumentException("La tolerància no pot ser negativa");
        }
    }

    /**
     * Executa el cicle complet de clustering: inicialització, assignació i
     * recalcul recurrent fins arribar a convergència o al màxim d'iteracions.
     */
    public void executar() {
        inicialitzarCentroides();
        boolean convergit = false;
        int iteracio = 0;
        while (!convergit && iteracio < maxIteracions) {
            assignarClusters();
            convergit = !recalcularCentroides();
            iteracio++;
        }
    }

    /**
     * Inicialitza la col·lecció de centroides segons l'estratègia concreta.
     */
    protected abstract void inicialitzarCentroides();

    /**
     * Assigna cada resposta al centroide més proper.
     */
    public void assignarClusters() {
        clusters.clear();
        for (RespostaEnquesta resposta : dades) {
            int millorIndex = 0;
            double millorDistancia = Double.MAX_VALUE;
            for (int i = 0; i < centroides.size(); i++) {
                Centroide centroide = centroides.get(i);
                double distancia = centroide.distancia(resposta);
                if (distancia < millorDistancia) {
                    millorDistancia = distancia;
                    millorIndex = i;
                }
            }
            clusters.computeIfAbsent(millorIndex, k -> new ArrayList<>()).add(resposta);
        }
    }

    /**
     * Recalcula tots els centroides a partir dels seus membres i indica si hi ha
     * hagut canvis rellevants.
     *
     * @return {@code true} si algun centroide s'ha mogut més que la tolerància
     */
    public boolean recalcularCentroides() {
        boolean actualitzat = false;
        for (Map.Entry<Integer, List<RespostaEnquesta>> entry : clusters.entrySet()) {
            int index = entry.getKey();
            List<RespostaEnquesta> membres = entry.getValue();
            if (membres.isEmpty()) {
                continue;
            }
            Centroide antic = centroides.get(index);
            Centroide nouCentroide = Centroide.desDeRespostes(membres);
            double distancia = antic.distancia(nouCentroide);
            if (distancia > tolerancia) {
                actualitzat = true;
            }
            centroides.set(index, nouCentroide);
        }
        return actualitzat;
    }

    /**
     * Retorna la partició actual de respostes.
     *
     * @return mapa de clusters amb les seves respostes
     */
    public Map<Integer, List<RespostaEnquesta>> getClusters() {
        return clusters;
    }

    /**
     * Proporciona la llista de centroides actuals.
     *
     * @return llista de centroides en l'ordre intern dels clusters
     */
    public List<Centroide> getCentroides() {
        return centroides;
    }

}
