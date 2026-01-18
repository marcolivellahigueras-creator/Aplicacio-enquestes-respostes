package Domini;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Controlador encarregat d'orquestrar els processos d'anàlisi i clustering.
 * NO té dependències de la capa de Persistència.
 */
public class CtrlAnalisi {
    private final CtrlResposta ctrlResposta;

    /**
     * Crea el controlador d'anàlisi usant el servei de respostes existent.
     *
     * @param ctrlResposta component encarregat de gestionar les respostes
     */
    public CtrlAnalisi(CtrlResposta ctrlResposta) {
        this.ctrlResposta = ctrlResposta;
    }

    /**
     * Executa l'algorisme K-means (amb o sense inicialització ++).
     *
     * @param idEnquesta identificador de l'enquesta
     * @param k nombre de clusters
     * @param maxIteracions límit d'iteracions
     * @param tolerancia llindar de convergència
     * @param inicialitzacioPlusPlus indica si s'ha d'usar K-means++
     * @return l'objecte de clustering ja calculat
     */
    public Clustering executarKmeans(
            String idEnquesta,
            int k,
            int maxIteracions,
            double tolerancia,
            boolean inicialitzacioPlusPlus) {
        List<RespostaEnquesta> dades = ctrlResposta.llistarRespostes(idEnquesta);
        if (dades.isEmpty()) {
            throw new IllegalStateException("No hi ha respostes per analitzar en l'enquesta " + idEnquesta);
        }
        Clustering clustering = construirClustering(dades, k, maxIteracions, tolerancia, inicialitzacioPlusPlus);
        clustering.executar();
        return clustering;
    }

    /**
     * Executa el mètode del colze (elbow method) per trobar el valor òptim de K,
     * avaluant diferents configuracions entre kMin i kMax i utilitzant la curvatura de SSE
     * per recomanar la millor configuració.
     *
     * @param idEnquesta identificador de l'enquesta
     * @param kMin valor mínim de k a provar
     * @param kMax valor màxim de k a provar
     * @param maxIteracions límit d'iteracions del K-means
     * @param tolerancia llindar de convergència
     * @param inicialitzacioPlusPlus indica si s'aplica K-means++
     * @return resultat amb la recomanació de k i mètriques per cada prova
     */
    public SeleccioK seleccionarKElbow(
            String idEnquesta,
            int kMin,
            int kMax,
            int maxIteracions,
            double tolerancia,
            boolean inicialitzacioPlusPlus) {
        List<RespostaEnquesta> dades = ctrlResposta.llistarRespostes(idEnquesta);
        if (dades.isEmpty()) {
            throw new IllegalStateException("No hi ha respostes per analitzar en l'enquesta " + idEnquesta);
        }
        if (kMin < 1) {
            throw new IllegalArgumentException("El valor mínim de k ha de ser positiu");
        }
        if (kMax < kMin) {
            throw new IllegalArgumentException("k màxim ha de ser més gran o igual que k mínim");
        }
        int maximPossible = Math.min(kMax, dades.size());
        if (maximPossible < kMin) {
            throw new IllegalArgumentException("No hi ha prou respostes per provar k=" + kMin);
        }

        List<Integer> valorsK = new ArrayList<>();
        List<Double> sses = new ArrayList<>();
        List<Clustering> clusterings = new ArrayList<>();
        List<Avaluacio> avaluacions = new ArrayList<>();

        for (int k = kMin; k <= maximPossible; k++) {
            Clustering clustering = construirClustering(dades, k, maxIteracions, tolerancia, inicialitzacioPlusPlus);
            clustering.executar();
            Avaluacio avaluacio = avaluar(clustering);
            valorsK.add(k);
            sses.add(avaluacio.getSse());
            clusterings.add(clustering);
            avaluacions.add(avaluacio);
        }

        return SeleccioK.detectar(valorsK, sses, clusterings, avaluacions);
    }

    /**
     * Calcula totes les mètriques de qualitat associades a un clustering.
     *
     * @param clustering resultat del qual extreure mètriques
     * @return instància amb les mètriques calculades
     */
    public Avaluacio avaluar(Clustering clustering) {
        Avaluacio avaluacio = new Avaluacio();
        avaluacio.calcularSilhueta(clustering);
        avaluacio.calcularSSE(clustering);
        avaluacio.calcularDaviesBouldin(clustering);
        avaluacio.calcularCalinskiHarabasz(clustering);
        return avaluacio;
    }

    /**
     * Exporta la informació de pertinença a clusters a format CSV (llista de files).
     *
     * @param idEnquesta enquesta origen
     * @param clustering resultat a exportar
     * @return llista de files per escriure al fitxer CSV
     */
    public List<List<String>> exportarClusters(String idEnquesta, Clustering clustering) {
        Map<String, RespostaEnquesta> respostes = ctrlResposta.obtenirRespostesMap(idEnquesta);
        IdentityHashMap<RespostaEnquesta, String> lookup = new IdentityHashMap<>();
        for (Map.Entry<String, RespostaEnquesta> entry : respostes.entrySet()) {
            lookup.put(entry.getValue(), entry.getKey());
        }
        List<List<String>> files = new ArrayList<>();
        // Afegir capçalera
        List<String> header = new ArrayList<>();
        header.add("ID Enquesta");
        header.add("ID Resposta");
        header.add("Cluster");
        header.add("Distància al centroide");
        files.add(header);
        List<Centroide> centroides = clustering.getCentroides();
        for (Map.Entry<Integer, List<RespostaEnquesta>> entry : clustering.getClusters().entrySet()) {
            int clusterId = entry.getKey();
            Centroide centroide = clusterId < centroides.size() ? centroides.get(clusterId) : null;
            for (RespostaEnquesta resposta : entry.getValue()) {
                String idResposta = lookup.getOrDefault(resposta, "");
                double distancia = centroide == null ? 0d : centroide.distancia(resposta);
                List<String> fila = new ArrayList<>();
                fila.add(idEnquesta);
                fila.add(idResposta);
                fila.add(Integer.toString(clusterId));
                fila.add(Double.toString(distancia));
                files.add(fila);
            }
        }
        return files;
    }

    private Clustering construirClustering(
            List<RespostaEnquesta> dades,
            int k,
            int maxIteracions,
            double tolerancia,
            boolean inicialitzacioPlusPlus) {
        return inicialitzacioPlusPlus
                ? new KmeansPlusPlus(dades, k, maxIteracions, tolerancia)
                : new Kmeans(dades, k, maxIteracions, tolerancia);
    }

}
