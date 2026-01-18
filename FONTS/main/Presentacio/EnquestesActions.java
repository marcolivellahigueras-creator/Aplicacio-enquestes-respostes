package Presentacio;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Interfície que defineix les accions disponibles per a la gestió d'enquestes.
 * Els Panels utilitzen aquesta interfície sense conèixer la implementació concreta.
 * Això permet que els Panels siguin independents i reusables.
 */
public interface EnquestesActions {
    
    // ==================== CONSULTES ====================
    
    /**
     * Llista totes les enquestes.
     * @return Llista de [id, titol, descripcio, numPreguntes]
     */
    List<String[]> llistarEnquestes();
    
    /**
     * Obté les dades d'una enquesta.
     * @return Map amb claus: "id", "titol", "descripcio", "numPreguntes"
     */
    Map<String, String> obtenirDadesEnquesta(String id);
    
    /**
     * Obté els IDs de totes les enquestes.
     */
    List<String> obtenirIdsEnquestes();
    
    /**
     * Llista les preguntes d'una enquesta.
     */
    List<Map<String, String>> llistarPreguntes(String idEnquesta);
    
    /**
     * Obté les dades d'una pregunta.
     */
    Map<String, String> obtenirDadesPregunta(String idEnquesta, String idPregunta);
    
    /**
     * Obté les dades d'una pregunta per índex.
     */
    Map<String, String> obtenirDadesPreguntaPerIndex(String idEnquesta, int index);
    
    /**
     * Obté el nombre de respostes d'una enquesta.
     */
    int obtenirNumRespostes(String idEnquesta);
    
    // ==================== MODIFICACIONS ====================
    
    /**
     * Crea una nova enquesta.
     * @return l'ID de l'enquesta creada
     */
    String crearEnquesta(String id, String titol, String descripcio);
    
    /**
     * Actualitza les dades d'una enquesta.
     */
    void actualitzarEnquesta(String id, String nouTitol, String novaDescripcio);
    
    /**
     * Elimina una enquesta.
     */
    void eliminarEnquesta(String id);
    
    // ==================== PREGUNTES ====================
    
    /**
     * Afegeix una pregunta numèrica.
     */
    void afegirPreguntaNumerica(String idEnquesta, String idPregunta, String enunciat,
                                 boolean obligatoria, double min, double max, double pes);
    
    /**
     * Afegeix una pregunta de text.
     */
    void afegirPreguntaText(String idEnquesta, String idPregunta, String enunciat,
                             boolean obligatoria, int maxCaracters, double pes);
    
    /**
     * Afegeix una pregunta de selecció única.
     */
    void afegirPreguntaSeleccioUnica(String idEnquesta, String idPregunta, String enunciat,
                                      boolean obligatoria, List<String> opcions,
                                      boolean ordreImporta, double pes);
    
    /**
     * Afegeix una pregunta de selecció múltiple.
     */
    void afegirPreguntaSeleccioMultiple(String idEnquesta, String idPregunta, String enunciat,
                                         boolean obligatoria, List<String> opcions,
                                         int minSeleccions, int maxSeleccions, double pes);
    
    /**
     * Elimina una pregunta per índex.
     */
    void eliminarPregunta(String idEnquesta, int indexPregunta);
    
    /**
     * Mou una pregunta dins de l'enquesta.
     */
    void mourePregunta(String idEnquesta, String idPregunta, int novaPosicio);
    
    /**
     * Actualitza una pregunta existent.
     */
    void actualitzarPregunta(String idEnquesta, int indexPregunta, String nouEnunciat,
                              boolean obligatoria, double pes);
    
    /**
     * Actualitza una pregunta numèrica.
     */
    void actualitzarPreguntaNumerica(String idEnquesta, int indexPregunta, String nouEnunciat,
                                      boolean obligatoria, double pes, double min, double max);
    
    /**
     * Actualitza una pregunta de selecció única.
     */
    void actualitzarPreguntaSeleccioUnica(String idEnquesta, int indexPregunta, String nouEnunciat,
                                           boolean obligatoria, double pes, List<String> opcions);
    
    /**
     * Actualitza una pregunta de selecció múltiple.
     */
    void actualitzarPreguntaSeleccioMultiple(String idEnquesta, int indexPregunta, String nouEnunciat,
                                              boolean obligatoria, double pes, List<String> opcions,
                                              int minSeleccions, int maxSeleccions);
    
    /**
     * Actualitza una pregunta de text.
     */
    void actualitzarPreguntaText(String idEnquesta, int indexPregunta, String nouEnunciat,
                                  boolean obligatoria, double pes, int maxCaracters);
    
    // ==================== IMPORTACIÓ/EXPORTACIÓ ====================
    
    /**
     * Importa enquestes des d'un fitxer CSV.
     * @return nombre d'enquestes importades
     */
    int importarEnquestesCsv(Path path) throws IOException;
    
    /**
     * Exporta enquestes a un fitxer CSV.
     */
    void exportarEnquestesCsv(Path path, List<String> idsEnquestes) throws IOException;
    
    // ==================== GENERACIÓ D'IDs ====================
    
    String generarIdEnquesta();
    String generarIdPregunta();
}
