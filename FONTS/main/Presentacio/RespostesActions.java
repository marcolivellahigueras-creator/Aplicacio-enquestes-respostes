package Presentacio;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Interfície que defineix les accions disponibles per a la gestió de respostes.
 * Els Panels utilitzen aquesta interfície sense conèixer la implementació concreta.
 * Això permet que els Panels siguin independents i reusables.
 */
public interface RespostesActions {
    
    // ==================== CONSULTES ====================
    
    /**
     * Llista totes les enquestes (per seleccionar).
     * @return Llista de [id, titol, descripcio, numPreguntes]
     */
    List<String[]> llistarEnquestes();
    
    /**
     * Obté les dades d'una enquesta.
     */
    Map<String, String> obtenirDadesEnquesta(String id);
    
    /**
     * Obté els IDs de totes les enquestes.
     */
    List<String> obtenirIdsEnquestes();
    
    /**
     * Llista les respostes d'una enquesta.
     * @return Llista de [idResposta, numRespostes, estat]
     */
    List<String[]> llistarRespostes(String idEnquesta);
    
    /**
     * Obté els IDs de les respostes d'una enquesta.
     */
    List<String> obtenirIdsRespostes(String idEnquesta);
    
    /**
     * Obté les dades d'una resposta.
     * @return Map amb "_id" i respostes per pregunta
     */
    Map<String, String> obtenirDadesResposta(String idEnquesta, String idResposta);
    
    /**
     * Obté el nombre de respostes d'una enquesta.
     */
    int obtenirNumRespostes(String idEnquesta);
    
    /**
     * Llista les preguntes d'una enquesta.
     */
    List<Map<String, String>> llistarPreguntes(String idEnquesta);
    
    // ==================== MODIFICACIONS ====================
    
    /**
     * Crea una nova resposta buida.
     * @return l'ID de la resposta creada
     */
    String crearResposta(String idEnquesta, String idResposta);
    
    /**
     * Elimina una resposta.
     */
    void eliminarResposta(String idEnquesta, String idResposta);
    
    /**
     * Elimina totes les respostes d'una enquesta.
     */
    void eliminarRespostesEnquesta(String idEnquesta);
    
    /**
     * Elimina la resposta d'una pregunta específica.
     */
    void eliminarRespostaPregunta(String idEnquesta, String idResposta, String idPregunta);
    
    // ==================== AFEGIR RESPOSTES ====================
    
    /**
     * Afegeix o actualitza una resposta numèrica.
     */
    void afegirRespostaNumerica(String idEnquesta, String idResposta, String idPregunta, Double valor);
    
    /**
     * Afegeix o actualitza una resposta de text.
     */
    void afegirRespostaText(String idEnquesta, String idResposta, String idPregunta, String valor);
    
    /**
     * Afegeix o actualitza una resposta de selecció única.
     */
    void afegirRespostaSeleccioUnica(String idEnquesta, String idResposta, String idPregunta, String valor);
    
    /**
     * Afegeix o actualitza una resposta de selecció múltiple.
     */
    void afegirRespostaSeleccioMultiple(String idEnquesta, String idResposta, String idPregunta, Set<String> valors);
    
    // ==================== IMPORTACIÓ/EXPORTACIÓ ====================
    
    /**
     * Importa respostes des d'un fitxer CSV.
     * @return nombre de respostes importades
     */
    int importarRespostesCsv(Path path) throws IOException;
    
    /**
     * Exporta respostes a un fitxer CSV.
     */
    void exportarRespostesCsv(Path path, String idEnquesta, List<String> idsRespostes) throws IOException;
    
    // ==================== GENERACIÓ D'IDs ====================
    
    String generarIdResposta();
}
