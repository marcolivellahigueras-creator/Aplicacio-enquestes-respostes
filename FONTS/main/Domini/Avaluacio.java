package Domini;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Calcula mètriques de qualitat dels resultats de clustering.
 * <p>
 * Proporciona els següents índexs per avaluar la qualitat d'un clustering:
 * </p>
 * <ul>
 *   <li><b>Silhueta</b>: mesura la cohesió i separació dels clusters (entre -1 i 1, com més alt millor)</li>
 *   <li><b>SSE</b>: suma dels errors quadràtics (com més baix millor)</li>
 *   <li><b>Davies-Bouldin</b>: relació entre dispersió i separació (com més baix millor)</li>
 *   <li><b>Calinski-Harabasz</b>: ràtio de variància entre/dins clusters (com més alt millor)</li>
 * </ul>
 * 
 * @see SeleccioK per a la selecció automàtica del nombre de clusters
 */
public class Avaluacio {

    private double silhueta;
    private double sse;
    private double daviesBouldin;
    private double calinskiHarabasz;
    private List<Double> ssePerCluster;

    /**
     * Construeix una instància d'avaluació amb valors inicials a 0.
     */
    public Avaluacio() {
        this.silhueta = 0d;
        this.sse = 0d;
        this.daviesBouldin = 0d;
        this.calinskiHarabasz = 0d;
        this.ssePerCluster = Collections.emptyList();
    }

    // ==================== GETTERS ====================

    /**
     * Obté la puntuació de silhueta calculada.
     *
     * @return valor de silhueta entre -1 i 1
     */
    public double getSilhueta() {
        return silhueta;
    }

    /**
     * Recupera la suma dels errors quadràtics (SSE) acumulada.
     *
     * @return SSE global dels clusters analitzats
     */
    public double getSse() {
        return sse;
    }

    /**
     * Proporciona l'índex de Davies-Bouldin calculat.
     *
     * @return valor de Davies-Bouldin (com més baix millor)
     */
    public double getDaviesBouldin() {
        return daviesBouldin;
    }

    /**
     * Proporciona l'índex de Calinski-Harabasz calculat.
     *
     * @return valor de Calinski-Harabasz (com més alt millor)
     */
    public double getCalinskiHarabasz() {
        return calinskiHarabasz;
    }

    /**
     * Obté el detall del SSE calculat per a cada cluster.
     *
     * @return llista immutable amb el SSE de cada cluster
     */
    public List<Double> getSsePerCluster() {
        return ssePerCluster == null ? Collections.emptyList() : ssePerCluster;
    }

    // ==================== CÀLCUL DE MÈTRIQUES ====================

    /**
     * Calcula totes les mètriques disponibles per al clustering indicat.
     *
     * @param clustering resultat del procés de clustering que es vol analitzar
     * @return aquesta instància per permetre encadenament
     */
    public Avaluacio calcularTot(Clustering clustering) {
        Objects.requireNonNull(clustering, "Cal proporcionar un clustering");
        calcularSSE(clustering);
        calcularSilhueta(clustering);
        calcularDaviesBouldin(clustering);
        calcularCalinskiHarabasz(clustering);
        return this;
    }

    /**
     * Calcula el valor de silhueta per a un clustering.
     * <p>
     * La silhueta mesura com de similar és cada punt al seu propi cluster
     * en comparació amb els altres clusters. Valors propers a 1 indiquen
     * clusters ben definits, mentre que valors negatius suggereixen
     * assignacions incorrectes.
     * </p>
     *
     * @param clustering resultat del procés de clustering
     */
    public void calcularSilhueta(Clustering clustering) {
        Map<Integer, List<RespostaEnquesta>> clusters = clustering.getClusters();
        
        double sumaSilhuetes = 0d;
        int totalPunts = 0;

        for (Map.Entry<Integer, List<RespostaEnquesta>> entry : clusters.entrySet()) {
            List<RespostaEnquesta> membres = entry.getValue();
            
            for (RespostaEnquesta resposta : membres) {
                double cohesio = calcularCohesio(resposta, membres);
                double separacio = calcularSeparacio(resposta, entry.getKey(), clusters);
                
                sumaSilhuetes += calcularSilhuetaPunt(cohesio, separacio);
                totalPunts++;
            }
        }

        this.silhueta = totalPunts == 0 ? 0d : sumaSilhuetes / totalPunts;
    }

    /**
     * Calcula la suma del error quadràtic (SSE) i el desglossament per cluster.
     * <p>
     * El SSE mesura la compacitat dels clusters. És la suma de les distàncies
     * al quadrat de cada punt al seu centroide.
     * </p>
     *
     * @param clustering resultat del clustering avaluat
     */
    public void calcularSSE(Clustering clustering) {
        Map<Integer, List<RespostaEnquesta>> clusters = clustering.getClusters();
        List<Centroide> centroides = clustering.getCentroides();

        List<Double> sseCluster = new ArrayList<>(Collections.nCopies(centroides.size(), 0d));
        double sseTotal = 0d;

        for (int i = 0; i < centroides.size(); i++) {
            List<RespostaEnquesta> membres = clusters.get(i);
            if (membres == null || membres.isEmpty()) {
                continue;
            }

            double sseActual = calcularSSECluster(centroides.get(i), membres);
            sseCluster.set(i, sseActual);
            sseTotal += sseActual;
        }

        this.sse = sseTotal;
        this.ssePerCluster = Collections.unmodifiableList(sseCluster);
    }

    /**
     * Calcula l'índex de Davies-Bouldin.
     * <p>
     * Aquest índex mesura la similitud mitjana entre cada cluster i el seu
     * cluster més similar. Valors més baixos indiquen millor separació.
     * </p>
     *
     * @param clustering resultat del clustering avaluat
     */
    public void calcularDaviesBouldin(Clustering clustering) {
        Map<Integer, List<RespostaEnquesta>> clusters = clustering.getClusters();
        List<Centroide> centroides = clustering.getCentroides();
        int k = centroides.size();

        if (k < 2) {
            this.daviesBouldin = 0d;
            return;
        }

        double[] dispersions = calcularDispersions(clusters, centroides);
        double sumaMaxRij = calcularSumaMaxRij(centroides, dispersions);

        this.daviesBouldin = sumaMaxRij / k;
    }

    /**
     * Calcula l'índex de Calinski-Harabasz.
     * <p>
     * Aquest índex (també conegut com Variance Ratio Criterion) mesura
     * la proporció entre la dispersió entre clusters i la dispersió dins
     * dels clusters. Valors més alts indiquen millor clustering.
     * </p>
     *
     * @param clustering resultat del clustering avaluat
     */
    public void calcularCalinskiHarabasz(Clustering clustering) {
        Map<Integer, List<RespostaEnquesta>> clusters = clustering.getClusters();
        List<Centroide> centroides = clustering.getCentroides();
        int k = centroides.size();

        List<RespostaEnquesta> totesRespostes = obtenirTotesRespostes(clusters);
        int n = totesRespostes.size();

        if (k <= 1 || n <= k) {
            this.calinskiHarabasz = 0d;
            return;
        }

        Centroide centroideGlobal = Centroide.desDeRespostes(totesRespostes);
        double dispersioEntre = calcularDispersioEntre(clusters, centroides, centroideGlobal);
        
        calcularSSE(clustering);
        double dispersioDins = this.sse;

        this.calinskiHarabasz = calcularRatioCH(dispersioEntre, dispersioDins, k, n);
    }

    /**
     * Genera un informe textual amb totes les mètriques calculades.
     *
     * @return informe multilínia apte per mostrar per pantalla
     */
    public String generarInforme() {
        String nl = System.lineSeparator();
        return "Silhueta: " + silhueta
                + nl + "SSE: " + sse
                + nl + "Calinski-Harabasz: " + calinskiHarabasz
                + nl + "Davies-Bouldin: " + daviesBouldin;
    }

    // ==================== MÈTODES AUXILIARS PRIVATS ====================

    /**
     * Calcula la cohesió (distància mitjana als punts del propi cluster).
     */
    private double calcularCohesio(RespostaEnquesta resposta, List<RespostaEnquesta> membres) {
        if (membres.size() <= 1) {
            return 0d;
        }

        double suma = 0d;
        for (RespostaEnquesta altre : membres) {
            if (resposta != altre) {
                suma += resposta.calcularDistancia(altre);
            }
        }

        return suma / (membres.size() - 1);
    }

    /**
     * Calcula la separació (distància mitjana al cluster més proper).
     */
    private double calcularSeparacio(RespostaEnquesta resposta, int clusterActual,
                                      Map<Integer, List<RespostaEnquesta>> clusters) {
        double millorDistancia = Double.MAX_VALUE;

        for (Map.Entry<Integer, List<RespostaEnquesta>> entry : clusters.entrySet()) {
            if (entry.getKey() == clusterActual || entry.getValue().isEmpty()) {
                continue;
            }

            double distanciaMitjana = calcularDistanciaMitjana(resposta, entry.getValue());
            millorDistancia = Math.min(millorDistancia, distanciaMitjana);
        }

        return millorDistancia == Double.MAX_VALUE ? 0d : millorDistancia;
    }

    /**
     * Calcula la distància mitjana d'un punt a un conjunt de punts.
     */
    private double calcularDistanciaMitjana(RespostaEnquesta resposta, List<RespostaEnquesta> altres) {
        double suma = 0d;
        for (RespostaEnquesta altre : altres) {
            suma += resposta.calcularDistancia(altre);
        }
        return suma / altres.size();
    }

    /**
     * Calcula el valor de silhueta per a un punt individual.
     */
    private double calcularSilhuetaPunt(double cohesio, double separacio) {
        double denominador = Math.max(cohesio, separacio);
        return denominador == 0d ? 0d : (separacio - cohesio) / denominador;
    }

    /**
     * Calcula el SSE d'un cluster individual.
     */
    private double calcularSSECluster(Centroide centroide, List<RespostaEnquesta> membres) {
        double suma = 0d;
        for (RespostaEnquesta resposta : membres) {
            double distancia = centroide.distancia(resposta);
            suma += distancia * distancia;
        }
        return suma;
    }

    /**
     * Calcula les dispersions (distància mitjana al centroide) de cada cluster.
     */
    private double[] calcularDispersions(Map<Integer, List<RespostaEnquesta>> clusters, 
                                          List<Centroide> centroides) {
        double[] dispersions = new double[centroides.size()];

        for (int i = 0; i < centroides.size(); i++) {
            List<RespostaEnquesta> membres = clusters.get(i);
            if (membres == null || membres.isEmpty()) {
                dispersions[i] = 0d;
                continue;
            }

            double suma = 0d;
            for (RespostaEnquesta resposta : membres) {
                suma += centroides.get(i).distancia(resposta);
            }
            dispersions[i] = suma / membres.size();
        }

        return dispersions;
    }

    /**
     * Calcula la suma dels màxims Rij per a l'índex Davies-Bouldin.
     */
    private double calcularSumaMaxRij(List<Centroide> centroides, double[] dispersions) {
        double suma = 0d;
        int k = centroides.size();

        for (int i = 0; i < k; i++) {
            double maxRij = 0d;

            for (int j = 0; j < k; j++) {
                if (i == j) continue;

                double distancia = centroides.get(i).distancia(centroides.get(j));
                if (distancia == 0d) continue;

                double rij = (dispersions[i] + dispersions[j]) / distancia;
                maxRij = Math.max(maxRij, rij);
            }

            suma += maxRij;
        }

        return suma;
    }

    /**
     * Obté totes les respostes de tots els clusters.
     */
    private List<RespostaEnquesta> obtenirTotesRespostes(Map<Integer, List<RespostaEnquesta>> clusters) {
        List<RespostaEnquesta> totes = new ArrayList<>();
        for (List<RespostaEnquesta> membres : clusters.values()) {
            totes.addAll(membres);
        }
        return totes;
    }

    /**
     * Calcula la dispersió entre clusters (between-cluster variance).
     */
    private double calcularDispersioEntre(Map<Integer, List<RespostaEnquesta>> clusters,
                                           List<Centroide> centroides, Centroide global) {
        double suma = 0d;

        for (int i = 0; i < centroides.size(); i++) {
            List<RespostaEnquesta> membres = clusters.get(i);
            if (membres == null || membres.isEmpty()) continue;

            double distancia = centroides.get(i).distancia(global);
            suma += membres.size() * distancia * distancia;
        }

        return suma;
    }

    /**
     * Calcula el ràtio de Calinski-Harabasz.
     */
    private double calcularRatioCH(double dispersioEntre, double dispersioDins, int k, int n) {
        double numerador = dispersioEntre / (k - 1);
        double denominador = (n - k) <= 0 ? 0d : dispersioDins / (n - k);
        return denominador == 0d ? 0d : numerador / denominador;
    }
}
