package Domini;

import Persistencia.CtrlPersistencia;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.UUID;
import java.util.Locale;
import java.util.IdentityHashMap;
import java.util.Set;

/**
 * Controlador principal del domini que actua com a façana per coordinar
 * totes les operacions sobre enquestes, respostes i anàlisi.
 * 
 * És l'ÚNIC punt de comunicació entre la capa de Presentació i la capa de Domini,
 * i entre la capa de Domini i la capa de Persistència.
 * 
 * IMPORTANT: Aquesta classe només exposa mètodes que retornen tipus bàsics
 * (String, int, double, boolean, Map, List) per respectar l'arquitectura de 3 capes.
 * La capa de Presentació NO ha de conèixer les classes internes del Domini.
 */
public class CtrlDomini {
    private final CtrlEnquesta ctrlEnquesta;
    private final CtrlResposta ctrlResposta;
    private final CtrlAnalisi ctrlAnalisi;
    private final CtrlPersistencia ctrlPersistencia;
    
    // Cache per l'anàlisi (només accessible internament)
    private Clustering darrerClustering;
    private String enquestaClustering;
    private Avaluacio darreraAvaluacio;
    private SeleccioK darreraSeleccioK;

    /**
     * Construeix el controlador principal inicialitzant tots els controladors del domini
     * i el controlador de persistència.
     */
    public CtrlDomini() {
        this.ctrlPersistencia = new CtrlPersistencia();
        this.ctrlEnquesta = new CtrlEnquesta();
        this.ctrlResposta = new CtrlResposta(ctrlEnquesta);
        this.ctrlAnalisi = new CtrlAnalisi(ctrlResposta);
    }

    // ==================== OPERACIONS D'ENQUESTES ====================

    /**
     * Crea una nova enquesta amb l'identificador i títol especificats.
     *
     * @param id identificador únic de l'enquesta
     * @param titol títol descriptiu de l'enquesta
     * @return l'ID de l'enquesta creada
     */
    public String crearEnquesta(String id, String titol) {
        Enquesta e = ctrlEnquesta.crearEnquesta(id, titol, "");
        return e.getId();
    }

    /**
     * Crea una nova enquesta amb l'identificador, títol i descripció especificats.
     *
     * @param id identificador únic de l'enquesta
     * @param titol títol descriptiu de l'enquesta
     * @param descripcio descripció de l'enquesta
     * @return l'ID de l'enquesta creada
     */
    public String crearEnquestaAmbDescripcio(String id, String titol, String descripcio) {
        Enquesta e = ctrlEnquesta.crearEnquesta(id, titol, descripcio);
        return e.getId();
    }

    /**
     * Obté les dades d'una enquesta com a Map.
     * Claus: "id", "titol", "descripcio", "numPreguntes"
     *
     * @param id identificador de l'enquesta
     * @return Map amb les dades o null si no existeix
     */
    public Map<String, String> obtenirDadesEnquesta(String id) {
        Enquesta e = ctrlEnquesta.obtenirEnquesta(id);
        if (e == null) return null;
        Map<String, String> dades = new LinkedHashMap<>();
        dades.put("id", e.getId());
        dades.put("titol", e.getTitol());
        dades.put("descripcio", e.getDescripcio());
        dades.put("numPreguntes", String.valueOf(e.getPreguntes().size()));
        return dades;
    }

    /**
     * Comprova si existeix una enquesta.
     *
     * @param id identificador de l'enquesta
     * @return true si existeix
     */
    public boolean existeixEnquesta(String id) {
        return ctrlEnquesta.obtenirEnquesta(id) != null;
    }

    /**
     * Actualitza les dades d'una enquesta.
     *
     * @param id identificador de l'enquesta
     * @param nouTitol nou títol
     * @param novaDescripcio nova descripció
     */
    public void actualitzarEnquesta(String id, String nouTitol, String novaDescripcio) {
        Enquesta e = ctrlEnquesta.obtenirEnquesta(id);
        if (e != null) {
            e.setTitol(nouTitol);
            e.setDescripcio(novaDescripcio);
        }
    }

    /**
     * Llista totes les enquestes disponibles.
     * Cada element és [id, titol, descripcio, numPreguntes]
     *
     * @return llista d'arrays amb les dades
     */
    public List<String[]> llistarEnquestes() {
        List<String[]> resultat = new ArrayList<>();
        for (Enquesta e : ctrlEnquesta.llistarEnquestes()) {
            resultat.add(new String[]{
                e.getId(),
                e.getTitol(),
                e.getDescripcio(),
                String.valueOf(e.getPreguntes().size())
            });
        }
        return resultat;
    }

    /**
     * Obté els IDs de totes les enquestes.
     *
     * @return llista d'IDs
     */
    public List<String> obtenirIdsEnquestes() {
        List<String> ids = new ArrayList<>();
        for (Enquesta e : ctrlEnquesta.llistarEnquestes()) {
            ids.add(e.getId());
        }
        return ids;
    }

    /**
     * Elimina una enquesta i totes les seves respostes associades.
     *
     * @param id identificador de l'enquesta a eliminar
     */
    public void eliminarEnquesta(String id) {
        ctrlEnquesta.eliminarEnquesta(id);
    }

    // ==================== OPERACIONS DE PREGUNTES ====================

    /**
     * Afegeix una pregunta numèrica a una enquesta.
     */
    public void afegirPreguntaNumerica(String idEnquesta, String idPregunta, String enunciat, 
                                        boolean obligatoria, double min, double max, double pes) {
        Enquesta e = ctrlEnquesta.obtenirEnquesta(idEnquesta);
        if (e != null) {
            PreguntaNum p = new PreguntaNum(idPregunta, enunciat, obligatoria, min, max);
            p.setPes(pes);
            e.afegirPregunta(p);
        }
    }

    /**
     * Afegeix una pregunta de text a una enquesta.
     */
    public void afegirPreguntaText(String idEnquesta, String idPregunta, String enunciat, 
                                    boolean obligatoria, int maxCaracters, double pes) {
        Enquesta e = ctrlEnquesta.obtenirEnquesta(idEnquesta);
        if (e != null) {
            PreguntaText p = new PreguntaText(idPregunta, enunciat, obligatoria, maxCaracters);
            p.setPes(pes);
            e.afegirPregunta(p);
        }
    }

    /**
     * Afegeix una pregunta de selecció única a una enquesta.
     */
    public void afegirPreguntaSeleccioUnica(String idEnquesta, String idPregunta, String enunciat, 
                                             boolean obligatoria, List<String> opcions, 
                                             boolean ordreImporta, double pes) {
        Enquesta e = ctrlEnquesta.obtenirEnquesta(idEnquesta);
        if (e != null) {
            PreguntaSeleccioUnica p = new PreguntaSeleccioUnica(idPregunta, enunciat, obligatoria, opcions, ordreImporta);
            p.setPes(pes);
            e.afegirPregunta(p);
        }
    }

    /**
     * Afegeix una pregunta de selecció múltiple a una enquesta.
     */
    public void afegirPreguntaSeleccioMultiple(String idEnquesta, String idPregunta, String enunciat, 
                                                boolean obligatoria, List<String> opcions, 
                                                int minSeleccions, int maxSeleccions, double pes) {
        Enquesta e = ctrlEnquesta.obtenirEnquesta(idEnquesta);
        if (e != null) {
            PreguntaSeleccioMultiple p = new PreguntaSeleccioMultiple(idPregunta, enunciat, obligatoria, 
                                                                       opcions, minSeleccions, maxSeleccions);
            p.setPes(pes);
            e.afegirPregunta(p);
        }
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
        List<Map<String, String>> resultat = new ArrayList<>();
        Enquesta e = ctrlEnquesta.obtenirEnquesta(idEnquesta);
        if (e == null) return resultat;
        
        for (Pregunta p : e.getPreguntes()) {
            Map<String, String> dades = new LinkedHashMap<>();
            dades.put("id", p.getId());
            dades.put("enunciat", p.getEnunciat());
            dades.put("obligatoria", String.valueOf(p.isObligatoria()));
            dades.put("pes", String.valueOf(p.getPes()));
            
            if (p instanceof PreguntaNum pn) {
                dades.put("tipus", "numerica");
                dades.put("min", String.valueOf(pn.getValorMin()));
                dades.put("max", String.valueOf(pn.getValorMax()));
            } else if (p instanceof PreguntaText pt) {
                dades.put("tipus", "text");
                dades.put("maxCaracters", String.valueOf(pt.getNumCaracters()));
            } else if (p instanceof PreguntaSeleccioMultiple psm) {
                dades.put("tipus", "seleccio_multiple");
                dades.put("opcions", String.join("|", psm.getOpcions()));
                dades.put("minSeleccions", String.valueOf(psm.getMinOpcions()));
                dades.put("maxSeleccions", String.valueOf(psm.getMaxOpcions()));
            } else if (p instanceof PreguntaSeleccioUnica psu) {
                dades.put("tipus", "seleccio_unica");
                dades.put("opcions", String.join("|", psu.getOpcions()));
                dades.put("ordreImporta", String.valueOf(psu.esOrdenada()));
            }
            resultat.add(dades);
        }
        return resultat;
    }

    /**
     * Obté les dades d'una pregunta específica.
     */
    public Map<String, String> obtenirDadesPregunta(String idEnquesta, String idPregunta) {
        List<Map<String, String>> preguntes = llistarPreguntes(idEnquesta);
        for (Map<String, String> p : preguntes) {
            if (p.get("id").equals(idPregunta)) {
                return p;
            }
        }
        return null;
    }

    /**
     * Obté les dades d'una pregunta per índex.
     */
    public Map<String, String> obtenirDadesPreguntaPerIndex(String idEnquesta, int index) {
        List<Map<String, String>> preguntes = llistarPreguntes(idEnquesta);
        if (index >= 0 && index < preguntes.size()) {
            return preguntes.get(index);
        }
        return null;
    }

    /**
     * Elimina una pregunta per índex.
     */
    public void eliminarPregunta(String idEnquesta, int indexPregunta) {
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(idEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("No existeix l'enquesta " + idEnquesta);
        }
        List<Pregunta> preguntes = enquesta.getPreguntes();
        if (indexPregunta < 0 || indexPregunta >= preguntes.size()) {
            throw new IllegalArgumentException("Índex de pregunta invàlid");
        }
        enquesta.eliminarPregunta(preguntes.get(indexPregunta).getId());
    }

    /**
     * Mou una pregunta dins de l'enquesta.
     */
    public void mourePregunta(String idEnquesta, String idPregunta, int novaPosicio) {
        Enquesta e = ctrlEnquesta.obtenirEnquesta(idEnquesta);
        if (e != null) {
            e.mourePregunta(idPregunta, novaPosicio);
        }
    }

    /**
     * Mou una pregunta dins d'una enquesta per índex.
     */
    public void mourePreguntaPerIndex(String idEnquesta, int indexOrigen, int indexDesti) {
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(idEnquesta);
        if (enquesta == null) {
            throw new IllegalArgumentException("No existeix l'enquesta " + idEnquesta);
        }
        List<Pregunta> preguntes = enquesta.getPreguntes();
        if (indexOrigen < 0 || indexOrigen >= preguntes.size()) {
            throw new IllegalArgumentException("Índex d'origen invàlid");
        }
        Pregunta pregunta = preguntes.get(indexOrigen);
        enquesta.mourePregunta(pregunta.getId(), indexDesti);
    }

    /**
     * Actualitza una pregunta existent.
     */
    public void actualitzarPregunta(String idEnquesta, int indexPregunta, String nouEnunciat, 
                                     boolean obligatoria, double pes) {
        Enquesta e = ctrlEnquesta.obtenirEnquesta(idEnquesta);
        if (e == null) return;
        List<Pregunta> preguntes = e.getPreguntes();
        if (indexPregunta < 0 || indexPregunta >= preguntes.size()) return;
        
        Pregunta p = preguntes.get(indexPregunta);
        p.setEnunciat(nouEnunciat);
        p.setObligatoria(obligatoria);
        p.setPes(pes);
    }

    /**
     * Actualitza una pregunta numèrica específicament (rang de valors).
     */
    public void actualitzarPreguntaNumerica(String idEnquesta, int indexPregunta, String nouEnunciat,
                                             boolean obligatoria, double pes, double min, double max) {
        Enquesta e = ctrlEnquesta.obtenirEnquesta(idEnquesta);
        if (e == null) return;
        List<Pregunta> preguntes = e.getPreguntes();
        if (indexPregunta < 0 || indexPregunta >= preguntes.size()) return;
        
        Pregunta p = preguntes.get(indexPregunta);
        if (p instanceof PreguntaNum pn) {
            pn.setEnunciat(nouEnunciat);
            pn.setObligatoria(obligatoria);
            pn.setPes(pes);
            pn.definirRang(min, max);
        }
    }

    /**
     * Actualitza una pregunta de selecció única (opcions).
     */
    public void actualitzarPreguntaSeleccioUnica(String idEnquesta, int indexPregunta, String nouEnunciat,
                                                  boolean obligatoria, double pes, List<String> opcions) {
        Enquesta e = ctrlEnquesta.obtenirEnquesta(idEnquesta);
        if (e == null) return;
        List<Pregunta> preguntes = e.getPreguntes();
        if (indexPregunta < 0 || indexPregunta >= preguntes.size()) return;
        
        Pregunta p = preguntes.get(indexPregunta);
        if (p instanceof PreguntaSeleccioUnica psu) {
            psu.setEnunciat(nouEnunciat);
            psu.setObligatoria(obligatoria);
            psu.setPes(pes);
            psu.substituirOpcions(opcions);
        }
    }

    /**
     * Actualitza una pregunta de selecció múltiple (opcions i límits).
     */
    public void actualitzarPreguntaSeleccioMultiple(String idEnquesta, int indexPregunta, String nouEnunciat,
                                                     boolean obligatoria, double pes, List<String> opcions,
                                                     int minSeleccions, int maxSeleccions) {
        Enquesta e = ctrlEnquesta.obtenirEnquesta(idEnquesta);
        if (e == null) return;
        List<Pregunta> preguntes = e.getPreguntes();
        if (indexPregunta < 0 || indexPregunta >= preguntes.size()) return;
        
        Pregunta p = preguntes.get(indexPregunta);
        if (p instanceof PreguntaSeleccioMultiple psm) {
            psm.setEnunciat(nouEnunciat);
            psm.setObligatoria(obligatoria);
            psm.setPes(pes);
            psm.substituirOpcions(opcions);
            psm.definirLimits(minSeleccions, maxSeleccions);
        }
    }

    /**
     * Actualitza una pregunta de text (límit de caràcters).
     */
    public void actualitzarPreguntaText(String idEnquesta, int indexPregunta, String nouEnunciat,
                                         boolean obligatoria, double pes, int maxCaracters) {
        Enquesta e = ctrlEnquesta.obtenirEnquesta(idEnquesta);
        if (e == null) return;
        List<Pregunta> preguntes = e.getPreguntes();
        if (indexPregunta < 0 || indexPregunta >= preguntes.size()) return;
        
        Pregunta p = preguntes.get(indexPregunta);
        if (p instanceof PreguntaText pt) {
            pt.setEnunciat(nouEnunciat);
            pt.setObligatoria(obligatoria);
            pt.setPes(pes);
            pt.setNumCaracters(maxCaracters);
        }
    }

    // ==================== OPERACIONS DE RESPOSTES ====================

    /**
     * Obté el nombre de respostes d'una enquesta.
     */
    public int obtenirNumRespostes(String idEnquesta) {
        return ctrlResposta.llistarRespostes(idEnquesta).size();
    }

    /**
     * Crea una nova resposta buida.
     * @return l'ID de la resposta creada o null si falla
     */
    public String crearResposta(String idEnquesta, String idResposta) {
        RespostaEnquesta r = ctrlResposta.crearResposta(idEnquesta, idResposta);
        return r != null ? r.getId() : null;
    }

    /**
     * Llista les respostes d'una enquesta. Cada element és [idResposta, numRespostes, estat].
     */
    public List<String[]> llistarRespostes(String idEnquesta) {
        List<String[]> resultat = new ArrayList<>();
        for (RespostaEnquesta r : ctrlResposta.llistarRespostes(idEnquesta)) {
            String estat = r.getRespostes().isEmpty() ? "Buida" : "Completa";
            resultat.add(new String[]{
                r.getId(),
                String.valueOf(r.getRespostes().size()),
                estat
            });
        }
        return resultat;
    }

    /**
     * Obté els IDs de les respostes d'una enquesta.
     */
    public List<String> obtenirIdsRespostes(String idEnquesta) {
        List<String> ids = new ArrayList<>();
        for (RespostaEnquesta r : ctrlResposta.llistarRespostes(idEnquesta)) {
            ids.add(r.getId());
        }
        return ids;
    }

    /**
     * Obté les dades d'una resposta. Retorna un Map amb les respostes per pregunta.
     * Claus: "_id" -> ID de la resposta, ID de pregunta -> valor de la resposta (com a String)
     */
    public Map<String, String> obtenirDadesResposta(String idEnquesta, String idResposta) {
        RespostaEnquesta r = ctrlResposta.obtenirResposta(idEnquesta, idResposta);
        if (r == null) return null;
        
        Map<String, String> dades = new LinkedHashMap<>();
        dades.put("_id", r.getId());
        
        for (Map.Entry<String, RespostaPregunta> entry : r.getRespostes().entrySet()) {
            String valor = obtenirValorResposta(entry.getValue());
            dades.put(entry.getKey(), valor);
        }
        return dades;
    }

    /**
     * Obté el valor d'una resposta com a String (mètode intern).
     */
    private String obtenirValorResposta(RespostaPregunta rp) {
        if (rp instanceof RespostaNum rn) {
            Double v = rn.getValorResposta();
            return v != null ? String.valueOf(v) : "";
        } else if (rp instanceof RespostaText rt) {
            return rt.getValorResposta() != null ? rt.getValorResposta() : "";
        } else if (rp instanceof RespostaSeleccioUnica rsu) {
            String opcio = rsu.getOpcioMarcada();
            return opcio != null ? opcio : "";
        } else if (rp instanceof RespostaSeleccioMultiple rsm) {
            Set<String> valors = rsm.getOpcionsMarcades();
            return valors != null ? String.join("|", valors) : "";
        }
        return "";
    }

    /**
     * Afegeix o actualitza una resposta numèrica.
     */
    public void afegirRespostaNumerica(String idEnquesta, String idResposta, String idPregunta, Double valor) {
        RespostaEnquesta r = ctrlResposta.obtenirResposta(idEnquesta, idResposta);
        if (r != null) {
            r.afegirResposta(new RespostaNum(idPregunta, valor));
        }
    }

    /**
     * Afegeix o actualitza una resposta de text.
     */
    public void afegirRespostaText(String idEnquesta, String idResposta, String idPregunta, String valor) {
        RespostaEnquesta r = ctrlResposta.obtenirResposta(idEnquesta, idResposta);
        if (r != null) {
            r.afegirResposta(new RespostaText(idPregunta, valor));
        }
    }

    /**
     * Afegeix o actualitza una resposta de selecció única.
     */
    public void afegirRespostaSeleccioUnica(String idEnquesta, String idResposta, String idPregunta, String valor) {
        RespostaEnquesta r = ctrlResposta.obtenirResposta(idEnquesta, idResposta);
        if (r != null) {
            r.afegirResposta(new RespostaSeleccioUnica(idPregunta, valor));
        }
    }

    /**
     * Afegeix o actualitza una resposta de selecció múltiple.
     */
    public void afegirRespostaSeleccioMultiple(String idEnquesta, String idResposta, String idPregunta, Set<String> valors) {
        RespostaEnquesta r = ctrlResposta.obtenirResposta(idEnquesta, idResposta);
        if (r != null) {
            r.afegirResposta(new RespostaSeleccioMultiple(idPregunta, valors));
        }
    }

    /**
     * Elimina una resposta d'una pregunta en una resposta d'enquesta.
     */
    public void eliminarRespostaPregunta(String idEnquesta, String idResposta, String idPregunta) {
        RespostaEnquesta r = ctrlResposta.obtenirResposta(idEnquesta, idResposta);
        if (r != null) {
            r.eliminarResposta(idPregunta);
        }
    }

    /**
     * Elimina totes les respostes d'una enquesta.
     */
    public void eliminarRespostesEnquesta(String idEnquesta) {
        Map<String, RespostaEnquesta> respostes = ctrlResposta.obtenirRespostesMap(idEnquesta);
        List<String> ids = new ArrayList<>(respostes.keySet());
        for (String id : ids) {
            ctrlResposta.eliminarResposta(idEnquesta, id);
        }
    }

    /**
     * Elimina una resposta concreta d'una enquesta.
     */
    public void eliminarResposta(String idEnquesta, String idResposta) {
        ctrlResposta.eliminarResposta(idEnquesta, idResposta);
    }

    // ==================== OPERACIONS D'IMPORTACIÓ/EXPORTACIÓ ====================

    /**
     * Importa enquestes des d'un fitxer CSV.
     * CtrlDomini llegeix el fitxer via CtrlPersistencia i passa les dades a CtrlEnquesta.
     *
     * @param path ruta del fitxer CSV
     * @return nombre d'enquestes importades
     * @throws IOException si hi ha error de lectura
     */
    public int importarEnquestesCsv(Path path) throws IOException {
        List<List<String>> files = ctrlPersistencia.llegirCsv(path);
        return ctrlEnquesta.importarEnquestes(files);
    }

    /**
     * Exporta enquestes a un fitxer CSV.
     *
     * @param path ruta del fitxer CSV de destinació
     * @param idsEnquestes identificadors de les enquestes a exportar
     * @throws IOException si hi ha error d'escriptura
     */
    public void exportarEnquestesCsv(Path path, List<String> idsEnquestes) throws IOException {
        List<List<String>> files = ctrlEnquesta.exportarEnquestes();
        ctrlPersistencia.escriureCsv(path, files);
    }

    /**
     * Importa respostes des d'un fitxer CSV.
     *
     * @param path ruta del fitxer CSV
     * @return nombre de respostes importades
     * @throws IOException si hi ha error de lectura
     */
    public int importarRespostesCsv(Path path) throws IOException {
        List<List<String>> files = ctrlPersistencia.llegirCsv(path);
        return ctrlResposta.importarRespostes(files);
    }

    /**
     * Exporta respostes a un fitxer CSV.
     *
     * @param path ruta del fitxer CSV de destinació
     * @param idEnquesta identificador de l'enquesta
     * @param idsRespostes identificadors de les respostes a exportar
     * @throws IOException si hi ha error d'escriptura
     */
    public void exportarRespostesCsv(Path path, String idEnquesta, List<String> idsRespostes) throws IOException {
        List<List<String>> files = ctrlResposta.exportarRespostes();
        ctrlPersistencia.escriureCsv(path, files);
    }

    // ==================== OPERACIONS D'ANÀLISI ====================

    /**
     * Executa l'algorisme K-means.
     * @return true si s'ha executat correctament
     */
    public boolean executarKmeans(String idEnquesta, int k, int maxIteracions, 
                                   double tolerancia, boolean kMeansPlusPlus) {
        try {
            darrerClustering = ctrlAnalisi.executarKmeans(idEnquesta, k, maxIteracions, tolerancia, kMeansPlusPlus);
            enquestaClustering = idEnquesta;
            if (darrerClustering != null) {
                darreraAvaluacio = ctrlAnalisi.avaluar(darrerClustering);
            }
            return darrerClustering != null;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Executa la selecció automàtica de K (mètode del colze).
     * @return true si s'ha executat correctament
     */
    public boolean seleccionarKElbow(String idEnquesta, int kMin, int kMax, 
                                      int maxIteracions, double tolerancia, boolean kMeansPlusPlus) {
        try {
            darreraSeleccioK = ctrlAnalisi.seleccionarKElbow(idEnquesta, kMin, kMax, maxIteracions, tolerancia, kMeansPlusPlus);
            return darreraSeleccioK != null;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Obté les dades de la darrera selecció de K.
     * Retorna Map amb: "millorK", "valorsK" (separats per |), "valorsSse" (separats per |)
     */
    public Map<String, String> obtenirDadesSeleccioK() {
        if (darreraSeleccioK == null) return null;
        Map<String, String> dades = new LinkedHashMap<>();
        dades.put("millorK", String.valueOf(darreraSeleccioK.getMillorK()));
        
        List<Integer> valorsK = darreraSeleccioK.getValorsK();
        List<Double> valorsSse = darreraSeleccioK.getValorsSse();
        
        StringBuilder sbK = new StringBuilder();
        StringBuilder sbSse = new StringBuilder();
        for (int i = 0; i < valorsK.size(); i++) {
            if (i > 0) { sbK.append("|"); sbSse.append("|"); }
            sbK.append(valorsK.get(i));
            sbSse.append(valorsSse.get(i));
        }
        dades.put("valorsK", sbK.toString());
        dades.put("valorsSse", sbSse.toString());
        return dades;
    }

    /**
     * Obté el millor K de la darrera selecció.
     */
    public int obtenirMillorK() {
        return darreraSeleccioK != null ? darreraSeleccioK.getMillorK() : -1;
    }

    /**
     * Obté les mètriques de l'avaluació del darrer clustering.
     * Retorna Map amb: "sse", "silhueta", "daviesBouldin", "calinskiHarabasz"
     */
    public Map<String, String> obtenirMetriquesAvaluacio() {
        if (darreraAvaluacio == null) return null;
        Map<String, String> dades = new LinkedHashMap<>();
        dades.put("sse", String.valueOf(darreraAvaluacio.getSse()));
        dades.put("silhueta", String.valueOf(darreraAvaluacio.getSilhueta()));
        dades.put("daviesBouldin", String.valueOf(darreraAvaluacio.getDaviesBouldin()));
        dades.put("calinskiHarabasz", String.valueOf(darreraAvaluacio.getCalinskiHarabasz()));
        return dades;
    }

    /**
     * Obté les dades dels clusters.
     * Retorna una llista de [idCluster, numElements, sseCluster]
     */
    public List<String[]> obtenirDadesClusters() {
        if (darrerClustering == null || darreraAvaluacio == null) return new ArrayList<>();
        
        List<String[]> resultat = new ArrayList<>();
        Map<Integer, List<RespostaEnquesta>> clusters = darrerClustering.getClusters();
        List<Double> ssePerCluster = darreraAvaluacio.getSsePerCluster();
        
        for (Map.Entry<Integer, List<RespostaEnquesta>> entry : clusters.entrySet()) {
            int clusterId = entry.getKey();
            int numElements = entry.getValue().size();
            double sse = clusterId < ssePerCluster.size() ? ssePerCluster.get(clusterId) : 0.0;
            resultat.add(new String[]{
                String.valueOf(clusterId),
                String.valueOf(numElements),
                String.valueOf(sse)
            });
        }
        return resultat;
    }

    /**
     * Obté els IDs de les respostes en un cluster específic.
     */
    public List<String> obtenirRespostesCluster(int clusterId) {
        if (darrerClustering == null || enquestaClustering == null) return new ArrayList<>();
        
        List<String> ids = new ArrayList<>();
        Map<Integer, List<RespostaEnquesta>> clusters = darrerClustering.getClusters();
        Map<String, RespostaEnquesta> respostesMap = ctrlResposta.obtenirRespostesMap(enquestaClustering);
        
        // Crear lookup invers
        Map<RespostaEnquesta, String> lookup = new IdentityHashMap<>();
        for (Map.Entry<String, RespostaEnquesta> entry : respostesMap.entrySet()) {
            lookup.put(entry.getValue(), entry.getKey());
        }
        
        List<RespostaEnquesta> respostesCluster = clusters.get(clusterId);
        if (respostesCluster != null) {
            for (RespostaEnquesta r : respostesCluster) {
                String id = lookup.get(r);
                if (id != null) ids.add(id);
            }
        }
        return ids;
    }

    /**
     * Exporta els resultats del clustering a CSV.
     */
    public void exportarClustersCsv(Path path) throws IOException {
        if (darrerClustering != null && enquestaClustering != null) {
            List<List<String>> files = ctrlAnalisi.exportarClusters(enquestaClustering, darrerClustering);
            ctrlPersistencia.escriureCsv(path, files);
        }
    }

    /**
     * Obté l'enquesta del clustering actiu.
     */
    public String obtenirEnquestaClustering() {
        return enquestaClustering;
    }

    /**
     * Comprova si hi ha un clustering actiu.
     */
    public boolean hiHaClusteringActiu() {
        return darrerClustering != null;
    }

    /**
     * Obté el nombre de clusters del darrer clustering.
     */
    public int obtenirNumClusters() {
        if (darrerClustering == null) return 0;
        return darrerClustering.getCentroides().size();
    }

    /**
     * Obté el total de punts en el darrer clustering.
     */
    public int obtenirTotalPuntsClustering() {
        if (darrerClustering == null) return 0;
        return darrerClustering.getClusters().values().stream()
            .mapToInt(List::size).sum();
    }

    // ==================== GENERACIÓ D'IDs ====================
    
    /**
     * Genera un ID únic per una enquesta.
     */
    public String generarIdEnquesta() {
        return "ENQ-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase(Locale.ROOT);
    }
    
    /**
     * Genera un ID únic per una pregunta.
     */
    public String generarIdPregunta() {
        return "PREG-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase(Locale.ROOT);
    }
    
    /**
     * Genera un ID únic per una resposta.
     */
    public String generarIdResposta() {
        return "RESP-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase(Locale.ROOT);
    }

}
