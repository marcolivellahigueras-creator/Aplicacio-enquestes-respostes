package Presentacio;

import Domini.CtrlDomini;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Set;

/**
 * Controlador de la capa de presentació que actua com a intermediari
 * entre la interfície gràfica i el domini.
 * 
 * PATRÓ FACADE: Proporciona un punt d'accés al domini.
 * 
 * IMPORTANT: Aquesta classe només pot importar Domini.CtrlDomini per respectar
 * l'arquitectura de 3 capes. Tot l'accés al domini es fa a través de CtrlDomini
 * que retorna només tipus bàsics (String, Map, List, etc.)
 * 
 * Els Panels i Dialogs NO han de conèixer aquesta classe directament.
 * MainFrame és l'únic que la utilitza i coordina les vistes.
 * 
 * Implementa les interfícies d'accions per permetre injecció de dependències.
 */
public class CtrlPresentacio implements EnquestesActions, RespostesActions, AnalisiActions {
    private final CtrlDomini ctrlDomini;

    /**
     * Construeix el controlador de presentació.
     */
    public CtrlPresentacio() {
        this.ctrlDomini = new CtrlDomini();
    }

    // ==================== OPERACIONS D'ENQUESTES ====================

    /**
     * Crea una nova enquesta.
     * @return l'ID de l'enquesta creada
     */
    public String crearEnquesta(String id, String titol, String descripcio) {
        return ctrlDomini.crearEnquestaAmbDescripcio(id, titol, descripcio);
    }

    /**
     * Obté les dades d'una enquesta com a Map.
     * Claus: "id", "titol", "descripcio", "numPreguntes"
     */
    public Map<String, String> obtenirDadesEnquesta(String id) {
        return ctrlDomini.obtenirDadesEnquesta(id);
    }

    /**
     * Actualitza les dades d'una enquesta.
     */
    public void actualitzarEnquesta(String id, String nouTitol, String novaDescripcio) {
        ctrlDomini.actualitzarEnquesta(id, nouTitol, novaDescripcio);
    }

    /**
     * Llista totes les enquestes. Cada element és [id, titol, descripcio, numPreguntes].
     */
    public List<String[]> llistarEnquestes() {
        return ctrlDomini.llistarEnquestes();
    }

    /**
     * Obté els IDs de totes les enquestes.
     */
    public List<String> obtenirIdsEnquestes() {
        return ctrlDomini.obtenirIdsEnquestes();
    }

    /**
     * Obté el nombre de respostes d'una enquesta.
     */
    public int obtenirNumRespostes(String idEnquesta) {
        return ctrlDomini.obtenirNumRespostes(idEnquesta);
    }

    /**
     * Mou una pregunta dins de l'enquesta.
     */
    public void mourePregunta(String idEnquesta, String idPregunta, int novaPosicio) {
        ctrlDomini.mourePregunta(idEnquesta, idPregunta, novaPosicio);
    }

    /**
     * Elimina una resposta d'una pregunta en una resposta d'enquesta.
     */
    public void eliminarRespostaPregunta(String idEnquesta, String idResposta, String idPregunta) {
        ctrlDomini.eliminarRespostaPregunta(idEnquesta, idResposta, idPregunta);
    }

    public void eliminarEnquesta(String id) {
        ctrlDomini.eliminarEnquesta(id);
    }

    // ==================== OPERACIONS DE PREGUNTES ====================

    /**
     * Afegeix una pregunta numèrica.
     */
    public void afegirPreguntaNumerica(String idEnquesta, String idPregunta, String enunciat, 
                                        boolean obligatoria, double min, double max, double pes) {
        ctrlDomini.afegirPreguntaNumerica(idEnquesta, idPregunta, enunciat, obligatoria, min, max, pes);
    }

    /**
     * Afegeix una pregunta de text.
     */
    public void afegirPreguntaText(String idEnquesta, String idPregunta, String enunciat, 
                                    boolean obligatoria, int maxCaracters, double pes) {
        ctrlDomini.afegirPreguntaText(idEnquesta, idPregunta, enunciat, obligatoria, maxCaracters, pes);
    }

    /**
     * Afegeix una pregunta de selecció única.
     */
    public void afegirPreguntaSeleccioUnica(String idEnquesta, String idPregunta, String enunciat, 
                                             boolean obligatoria, List<String> opcions, 
                                             boolean ordreImporta, double pes) {
        ctrlDomini.afegirPreguntaSeleccioUnica(idEnquesta, idPregunta, enunciat, obligatoria, opcions, ordreImporta, pes);
    }

    /**
     * Afegeix una pregunta de selecció múltiple.
     */
    public void afegirPreguntaSeleccioMultiple(String idEnquesta, String idPregunta, String enunciat, 
                                                boolean obligatoria, List<String> opcions, 
                                                int minSeleccions, int maxSeleccions, double pes) {
        ctrlDomini.afegirPreguntaSeleccioMultiple(idEnquesta, idPregunta, enunciat, obligatoria, opcions, minSeleccions, maxSeleccions, pes);
    }

    /**
     * Llista les preguntes d'una enquesta. Cada pregunta és un Map amb les seves dades.
     * Claus comunes: "id", "tipus", "enunciat", "obligatoria", "pes"
     * Per numèriques: "min", "max"
     * Per text: "maxCaracters"
     * Per selecció: "opcions" (separades per |), "ordreImporta"
     * Per múltiple: "minSeleccions", "maxSeleccions"
     */
    public List<Map<String, String>> llistarPreguntes(String idEnquesta) {
        return ctrlDomini.llistarPreguntes(idEnquesta);
    }

    /**
     * Obté les dades d'una pregunta específica.
     */
    public Map<String, String> obtenirDadesPregunta(String idEnquesta, String idPregunta) {
        return ctrlDomini.obtenirDadesPregunta(idEnquesta, idPregunta);
    }

    /**
     * Obté les dades d'una pregunta per índex.
     */
    public Map<String, String> obtenirDadesPreguntaPerIndex(String idEnquesta, int index) {
        return ctrlDomini.obtenirDadesPreguntaPerIndex(idEnquesta, index);
    }

    /**
     * Elimina una pregunta per índex.
     */
    public void eliminarPregunta(String idEnquesta, int indexPregunta) {
        ctrlDomini.eliminarPregunta(idEnquesta, indexPregunta);
    }

    /**
     * Actualitza una pregunta existent.
     */
    public void actualitzarPregunta(String idEnquesta, int indexPregunta, String nouEnunciat, 
                                     boolean obligatoria, double pes) {
        ctrlDomini.actualitzarPregunta(idEnquesta, indexPregunta, nouEnunciat, obligatoria, pes);
    }

    /**
     * Actualitza una pregunta numèrica específicament (rang de valors).
     */
    public void actualitzarPreguntaNumerica(String idEnquesta, int indexPregunta, String nouEnunciat,
                                             boolean obligatoria, double pes, double min, double max) {
        ctrlDomini.actualitzarPreguntaNumerica(idEnquesta, indexPregunta, nouEnunciat, obligatoria, pes, min, max);
    }

    /**
     * Actualitza una pregunta de selecció única (opcions).
     */
    public void actualitzarPreguntaSeleccioUnica(String idEnquesta, int indexPregunta, String nouEnunciat,
                                                  boolean obligatoria, double pes, List<String> opcions) {
        ctrlDomini.actualitzarPreguntaSeleccioUnica(idEnquesta, indexPregunta, nouEnunciat, obligatoria, pes, opcions);
    }

    /**
     * Actualitza una pregunta de selecció múltiple (opcions i límits).
     */
    public void actualitzarPreguntaSeleccioMultiple(String idEnquesta, int indexPregunta, String nouEnunciat,
                                                     boolean obligatoria, double pes, List<String> opcions,
                                                     int minSeleccions, int maxSeleccions) {
        ctrlDomini.actualitzarPreguntaSeleccioMultiple(idEnquesta, indexPregunta, nouEnunciat, obligatoria, pes, opcions, minSeleccions, maxSeleccions);
    }

    /**
     * Actualitza una pregunta de text (amb límit de caràcters).
     */
    public void actualitzarPreguntaText(String idEnquesta, int indexPregunta, String nouEnunciat,
                                         boolean obligatoria, double pes, int maxCaracters) {
        ctrlDomini.actualitzarPreguntaText(idEnquesta, indexPregunta, nouEnunciat, obligatoria, pes, maxCaracters);
    }

    // ==================== OPERACIONS DE RESPOSTES ====================

    /**
     * Crea una nova resposta buida.
     * @return l'ID de la resposta creada
     */
    public String crearResposta(String idEnquesta, String idResposta) {
        return ctrlDomini.crearResposta(idEnquesta, idResposta);
    }

    /**
     * Llista les respostes d'una enquesta. Cada element és [idResposta, numRespostes, estat].
     */
    public List<String[]> llistarRespostes(String idEnquesta) {
        return ctrlDomini.llistarRespostes(idEnquesta);
    }

    /**
     * Obté els IDs de les respostes d'una enquesta.
     */
    public List<String> obtenirIdsRespostes(String idEnquesta) {
        return ctrlDomini.obtenirIdsRespostes(idEnquesta);
    }

    /**
     * Obté les dades d'una resposta. Retorna un Map amb les respostes per pregunta.
     * Claus: "_id" -> ID de la resposta, ID de pregunta -> valor de la resposta (com a String)
     */
    public Map<String, String> obtenirDadesResposta(String idEnquesta, String idResposta) {
        return ctrlDomini.obtenirDadesResposta(idEnquesta, idResposta);
    }

    /**
     * Afegeix o actualitza una resposta numèrica.
     */
    public void afegirRespostaNumerica(String idEnquesta, String idResposta, String idPregunta, Double valor) {
        ctrlDomini.afegirRespostaNumerica(idEnquesta, idResposta, idPregunta, valor);
    }

    /**
     * Afegeix o actualitza una resposta de text.
     */
    public void afegirRespostaText(String idEnquesta, String idResposta, String idPregunta, String valor) {
        ctrlDomini.afegirRespostaText(idEnquesta, idResposta, idPregunta, valor);
    }

    /**
     * Afegeix o actualitza una resposta de selecció única.
     */
    public void afegirRespostaSeleccioUnica(String idEnquesta, String idResposta, String idPregunta, String valor) {
        ctrlDomini.afegirRespostaSeleccioUnica(idEnquesta, idResposta, idPregunta, valor);
    }

    /**
     * Afegeix o actualitza una resposta de selecció múltiple.
     */
    public void afegirRespostaSeleccioMultiple(String idEnquesta, String idResposta, String idPregunta, Set<String> valors) {
        ctrlDomini.afegirRespostaSeleccioMultiple(idEnquesta, idResposta, idPregunta, valors);
    }

    public void eliminarRespostesEnquesta(String idEnquesta) {
        ctrlDomini.eliminarRespostesEnquesta(idEnquesta);
    }

    public void eliminarResposta(String idEnquesta, String idResposta) {
        ctrlDomini.eliminarResposta(idEnquesta, idResposta);
    }

    // ==================== OPERACIONS D'IMPORTACIÓ/EXPORTACIÓ ====================

    public int importarEnquestesCsv(Path path) throws IOException {
        return ctrlDomini.importarEnquestesCsv(path);
    }

    public void exportarEnquestesCsv(Path path, List<String> idsEnquestes) throws IOException {
        ctrlDomini.exportarEnquestesCsv(path, idsEnquestes);
    }

    public int importarRespostesCsv(Path path) throws IOException {
        return ctrlDomini.importarRespostesCsv(path);
    }

    public void exportarRespostesCsv(Path path, String idEnquesta, List<String> idsRespostes) throws IOException {
        ctrlDomini.exportarRespostesCsv(path, idEnquesta, idsRespostes);
    }

    // ==================== OPERACIONS D'ANÀLISI ====================

    /**
     * Executa l'algorisme K-means.
     * @return true si s'ha executat correctament
     */
    public boolean executarKmeans(String idEnquesta, int k, int maxIteracions, 
                                   double tolerancia, boolean kMeansPlusPlus) {
        return ctrlDomini.executarKmeans(idEnquesta, k, maxIteracions, tolerancia, kMeansPlusPlus);
    }

    /**
     * Executa la selecció automàtica de K (mètode del colze).
     * @return true si s'ha executat correctament
     */
    public boolean seleccionarKElbow(String idEnquesta, int kMin, int kMax, 
                                      int maxIteracions, double tolerancia, boolean kMeansPlusPlus) {
        return ctrlDomini.seleccionarKElbow(idEnquesta, kMin, kMax, maxIteracions, tolerancia, kMeansPlusPlus);
    }

    /**
     * Obté les dades de la darrera selecció de K.
     * Retorna Map amb: "millorK", "valorsK" (separats per |), "valorsSse" (separats per |)
     */
    public Map<String, String> obtenirDadesSeleccioK() {
        return ctrlDomini.obtenirDadesSeleccioK();
    }

    /**
     * Obté el millor K de la darrera selecció.
     */
    public int obtenirMillorK() {
        return ctrlDomini.obtenirMillorK();
    }

    /**
     * Obté les mètriques de l'avaluació del darrer clustering.
     * Retorna Map amb: "sse", "silhueta", "daviesBouldin", "calinskiHarabasz"
     */
    public Map<String, String> obtenirMetriquesAvaluacio() {
        return ctrlDomini.obtenirMetriquesAvaluacio();
    }

    /**
     * Obté les dades dels clusters.
     * Retorna una llista de [idCluster, numElements, sseCluster]
     */
    public List<String[]> obtenirDadesClusters() {
        return ctrlDomini.obtenirDadesClusters();
    }

    /**
     * Obté els IDs de les respostes en un cluster específic.
     */
    public List<String> obtenirRespostesCluster(int clusterId) {
        return ctrlDomini.obtenirRespostesCluster(clusterId);
    }

    /**
     * Exporta els resultats del clustering a CSV.
     */
    public void exportarClustersCsv(Path path) throws IOException {
        ctrlDomini.exportarClustersCsv(path);
    }

    public String obtenirEnquestaClustering() {
        return ctrlDomini.obtenirEnquestaClustering();
    }

    public boolean hiHaClusteringActiu() {
        return ctrlDomini.hiHaClusteringActiu();
    }

    /**
     * Obté el nombre de clusters del darrer clustering.
     */
    public int obtenirNumClusters() {
        return ctrlDomini.obtenirNumClusters();
    }

    /**
     * Obté el total de punts en el darrer clustering.
     */
    public int obtenirTotalPuntsClustering() {
        return ctrlDomini.obtenirTotalPuntsClustering();
    }

    // ==================== GENERACIÓ D'IDs ====================
    
    public String generarIdEnquesta() {
        return ctrlDomini.generarIdEnquesta();
    }
    
    public String generarIdPregunta() {
        return ctrlDomini.generarIdPregunta();
    }
    
    public String generarIdResposta() {
        return ctrlDomini.generarIdResposta();
    }
}
