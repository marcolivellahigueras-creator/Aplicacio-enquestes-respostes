package Presentacio;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Interfície que defineix les accions disponibles per a l'anàlisi de clustering.
 * Els Panels utilitzen aquesta interfície sense conèixer la implementació concreta.
 * Això permet que els Panels siguin independents i reusables.
 */
public interface AnalisiActions {
    
    // ==================== CONSULTES D'ENQUESTES ====================
    
    /**
     * Llista totes les enquestes.
     * @return Llista de [id, titol, descripcio, numPreguntes]
     */
    List<String[]> llistarEnquestes();
    
    /**
     * Obté els IDs de totes les enquestes.
     * @return llista amb els identificadors de les enquestes
     */
    List<String> obtenirIdsEnquestes();
    
    /**
     * Obté les dades d'una enquesta.
     * @param id identificador de l'enquesta
     * @return mapa amb les dades de l'enquesta
     */
    Map<String, String> obtenirDadesEnquesta(String id);
    
    /**
     * Obté el nombre de respostes d'una enquesta.
     * @param idEnquesta identificador de l'enquesta
     * @return nombre de respostes
     */
    int obtenirNumRespostes(String idEnquesta);
    
    /**
     * Llista les respostes d'una enquesta.
     * @param idEnquesta identificador de l'enquesta
     * @return Llista de [idResposta, numRespostes, estat]
     */
    List<String[]> llistarRespostes(String idEnquesta);
    
    /**
     * Obté les dades d'una resposta.
     * @param idEnquesta identificador de l'enquesta
     * @param idResposta identificador de la resposta
     * @return mapa amb les dades de la resposta
     */
    Map<String, String> obtenirDadesResposta(String idEnquesta, String idResposta);
    
    /**
     * Llista les preguntes d'una enquesta.
     * @param idEnquesta identificador de l'enquesta
     * @return llista de mapes amb les dades de cada pregunta
     */
    List<Map<String, String>> llistarPreguntes(String idEnquesta);
    
    // ==================== EXECUCIÓ D'ANÀLISI ====================
    
    /**
     * Executa l'algorisme K-means.
     * @param idEnquesta identificador de l'enquesta
     * @param k nombre de clusters
     * @param maxIteracions màxim d'iteracions
     * @param tolerancia tolerància de convergència
     * @param kMeansPlusPlus si s'usa inicialització K-means++
     * @return true si s'ha executat correctament
     */
    boolean executarKmeans(String idEnquesta, int k, int maxIteracions,
                           double tolerancia, boolean kMeansPlusPlus);
    
    /**
     * Executa la selecció automàtica de K (mètode del colze).
     * @param idEnquesta identificador de l'enquesta
     * @param kMin valor mínim de K
     * @param kMax valor màxim de K
     * @param maxIteracions màxim d'iteracions
     * @param tolerancia tolerància de convergència
     * @param kMeansPlusPlus si s'usa inicialització K-means++
     * @return true si s'ha executat correctament
     */
    boolean seleccionarKElbow(String idEnquesta, int kMin, int kMax,
                              int maxIteracions, double tolerancia, boolean kMeansPlusPlus);
    
    // ==================== CONSULTES DE RESULTATS ====================
    
    /**
     * Comprova si hi ha un clustering actiu.
     * @return true si existeix un clustering actiu
     */
    boolean hiHaClusteringActiu();
    
    /**
     * Obté l'enquesta del clustering actiu.
     * @return identificador de l'enquesta del clustering actiu
     */
    String obtenirEnquestaClustering();
    
    /**
     * Obté les dades de la darrera selecció de K.
     * @return Map amb: "millorK", "valorsK" (separats per |), "valorsSse" (separats per |)
     */
    Map<String, String> obtenirDadesSeleccioK();
    
    /**
     * Obté el millor K de la darrera selecció.
     * @return el valor òptim de K
     */
    int obtenirMillorK();
    
    /**
     * Obté les mètriques de l'avaluació del darrer clustering.
     * @return Map amb: "sse", "silhueta", "daviesBouldin", "calinskiHarabasz"
     */
    Map<String, String> obtenirMetriquesAvaluacio();
    
    /**
     * Obté les dades dels clusters.
     * @return Llista de [idCluster, numElements, sseCluster]
     */
    List<String[]> obtenirDadesClusters();
    
    /**
     * Obté els IDs de les respostes en un cluster específic.
     * @param clusterId identificador del cluster
     * @return llista d'identificadors de respostes
     */
    List<String> obtenirRespostesCluster(int clusterId);
    
    /**
     * Obté el nombre de clusters del darrer clustering.
     * @return nombre de clusters
     */
    int obtenirNumClusters();
    
    /**
     * Obté el total de punts en el darrer clustering.
     * @return nombre total de punts
     */
    int obtenirTotalPuntsClustering();
    
    // ==================== EXPORTACIÓ ====================
    
    /**
     * Exporta els resultats del clustering a CSV.
     * @param path ruta del fitxer de sortida
     * @throws IOException si hi ha un error d'escriptura
     */
    void exportarClustersCsv(Path path) throws IOException;
}
