package Domini;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Controlador encarregat de gestionar les respostes d'una enquesta.
 * NO té dependències de la capa de Persistència.
 */
public class CtrlResposta {
    private final CtrlEnquesta ctrlEnquesta;
    private final Map<String, Map<String, RespostaEnquesta>> respostes; // enquestaId -> (respostaId -> resposta)

    /**
     * Inicialitza el controlador de respostes fent ús del gestor d'enquestes.
     */
    public CtrlResposta(CtrlEnquesta ctrlEnquesta) {
        this.ctrlEnquesta = ctrlEnquesta;
        this.respostes = new LinkedHashMap<>();
    }

    /**
     * Crea una resposta buida generant un identificador automàtic.
     */
    public RespostaEnquesta crearResposta(String idEnquesta) {
        return crearResposta(idEnquesta, null);
    }

    /**
     * Crea una resposta buida amb un identificador determinat (o generat si es
     * deixa en blanc).
     */
    public RespostaEnquesta crearResposta(String idEnquesta, String idResposta) {
        Map<String, RespostaEnquesta> mapa = mapaPerEnquesta(idEnquesta);
        String definitiu = (idResposta == null || idResposta.isBlank()) ? generarIdResposta() : idResposta.trim();
        if (mapa.containsKey(definitiu)) {
            throw new IllegalArgumentException("Ja existeix una resposta amb id " + definitiu);
        }
        Enquesta enquesta = ctrlEnquesta.obtenirEnquesta(idEnquesta);
        RespostaEnquesta resposta = new RespostaEnquesta(definitiu, enquesta);
        mapa.put(definitiu, resposta);
        return resposta;
    }

    /**
     * Elimina una resposta concreta d'una enquesta.
     */
    public void eliminarResposta(String idEnquesta, String idResposta) {
        Map<String, RespostaEnquesta> mapa = mapaPerEnquesta(idEnquesta);
        if (mapa.remove(idResposta) == null) {
            throw new IllegalArgumentException("No existeix la resposta amb id " + idResposta);
        }
    }

    /**
     * Obtén una resposta existent llançant excepció si no es troba.
     */
    public RespostaEnquesta obtenirResposta(String idEnquesta, String idResposta) {
        Map<String, RespostaEnquesta> mapa = mapaPerEnquesta(idEnquesta);
        RespostaEnquesta resposta = mapa.get(idResposta);
        if (resposta == null) {
            throw new IllegalArgumentException("No existeix la resposta amb id " + idResposta);
        }
        return resposta;
    }

    /**
     * Llista totes les respostes d'una enquesta concreta.
     */
    public List<RespostaEnquesta> llistarRespostes(String idEnquesta) {
        Map<String, RespostaEnquesta> mapa = mapaPerEnquesta(idEnquesta);
        return Collections.unmodifiableList(new ArrayList<>(mapa.values()));
    }

    /**
     * Retorna un mapa immutable id-resposta per a una enquesta.
     */
    public Map<String, RespostaEnquesta> obtenirRespostesMap(String idEnquesta) {
        Map<String, RespostaEnquesta> mapa = mapaPerEnquesta(idEnquesta);
        return Collections.unmodifiableMap(new LinkedHashMap<>(mapa));
    }

    /**
     * Importa respostes des de dades CSV ja llegides.
     * @param files llista de files CSV (ja llegides per CtrlDomini via CtrlPersistencia)
     * @return nombre de respostes importades
     * @throws IllegalArgumentException si les dades no tenen el format esperat
     */
    public int importarRespostes(List<List<String>> files) {
        if (files.isEmpty()) {
            throw new IllegalArgumentException("El fitxer està buit o no conté dades vàlides");
        }
        Map<String, Map<String, RespostaEnquesta>> resultat = copiarRespostes();
        int filesProcessades = 0;
        int respostesNoves = 0;
        List<String> avisos = new ArrayList<>();
        
        for (List<String> fila : files) {
            if (fila.size() < 4) {
                continue;
            }
            String idEnquesta = getValor(fila, 0);
            String idResposta = getValor(fila, 1);
            String idPregunta = getValor(fila, 2);
            String tipus = getValor(fila, 3);
            if (idEnquesta.isEmpty() || idResposta.isEmpty() || idPregunta.isEmpty() || tipus.isEmpty()) {
                continue;
            }
            filesProcessades++;
            
            // Verificar que l'enquesta existeix
            Enquesta enquesta;
            try {
                enquesta = ctrlEnquesta.obtenirEnquesta(idEnquesta);
            } catch (IllegalArgumentException e) {
                avisos.add(String.format("Enquesta '%s' no trobada - resposta ignorada (fila %d)", 
                    idEnquesta, files.indexOf(fila) + 1));
                continue;
            }
            
            // Verificar que la pregunta existeix a l'enquesta
            try {
                enquesta.obtenirPregunta(idPregunta);
            } catch (IllegalArgumentException e) {
                avisos.add(String.format("Pregunta '%s' no existeix a l'enquesta '%s' - resposta ignorada (fila %d)", 
                    idPregunta, idEnquesta, files.indexOf(fila) + 1));
                continue;
            }
            
            Map<String, RespostaEnquesta> mapa = resultat.computeIfAbsent(idEnquesta, id -> new LinkedHashMap<>());
            boolean novaResposta = !mapa.containsKey(idResposta);
            RespostaEnquesta resposta = mapa.computeIfAbsent(
                idResposta,
                id -> new RespostaEnquesta(id, enquesta));
            if (novaResposta) respostesNoves++;
            RespostaPregunta respostaPregunta = reconstruirResposta(idPregunta, tipus, fila);
            resposta.afegirResposta(respostaPregunta);
        }
        if (filesProcessades == 0) {
            throw new IllegalArgumentException("El fitxer no conté dades en el format esperat.\n" +
                "Format esperat: idEnquesta, idResposta, idPregunta, tipus, valor");
        }
        
        // Mostrar avisos si n'hi ha
        if (!avisos.isEmpty()) {
            System.err.println("\n⚠️  AVISOS D'IMPORTACIÓ (" + avisos.size() + " elements ignorats):");
            avisos.forEach(avis -> System.err.println("  • " + avis));
            System.err.println();
        }
        
        // Validar totes les respostes importades per assegurar que compleixen els requisits
        validarRespostesImportades(resultat);
        respostes.clear();
        respostes.putAll(resultat);
        return respostesNoves;
    }

    /**
     * Exporta totes les respostes a format CSV (llista de files).
     * @return llista de files per escriure al fitxer CSV
     */
    public List<List<String>> exportarRespostes() {
        List<List<String>> files = new ArrayList<>();
        for (Map.Entry<String, Map<String, RespostaEnquesta>> entry : respostes.entrySet()) {
            String idEnquesta = entry.getKey();
            Map<String, RespostaEnquesta> mapa = entry.getValue();
            for (Map.Entry<String, RespostaEnquesta> respostaEntry : mapa.entrySet()) {
                RespostaEnquesta resposta = respostaEntry.getValue();
                String idResposta = resposta.getId();
                for (RespostaPregunta respostaPregunta : resposta.getRespostes().values()) {
                    files.add(serialitzarResposta(idEnquesta, idResposta, respostaPregunta));
                }
            }
        }
        return files;
    }

    /**
     * Serialitza una resposta concreta a llista de columnes per exportar.
     */
    private List<String> serialitzarResposta(String idEnquesta, String idResposta, RespostaPregunta resposta) {
        List<String> fila = new ArrayList<>();
        fila.add(idEnquesta);
        fila.add(idResposta);
        fila.add(resposta.getIdPregunta());
        String tipus = resposta.getClass().getSimpleName();
        fila.add(tipus);
        if (resposta instanceof RespostaText respostaText) {
            fila.add(respostaText.getValorResposta());
        } else if (resposta instanceof RespostaNum respostaNum) {
            Double valor = respostaNum.getValorResposta();
            fila.add(valor == null ? "" : Double.toString(valor));
        } else if (resposta instanceof RespostaSeleccioUnica respostaUnica) {
            fila.add(respostaUnica.getOpcioMarcada() == null ? "" : respostaUnica.getOpcioMarcada());
        } else if (resposta instanceof RespostaSeleccioMultiple respostaMultiple) {
            fila.add(encodeOpcions(respostaMultiple.getOpcionsMarcades()));
        } else {
            fila.add("");
        }
        return fila;
    }

    /**
     * Reconstrueix la resposta adequada segons el tipus especificat.
     */
    private RespostaPregunta reconstruirResposta(String idPregunta, String tipusRaw, List<String> fila) {
        String tipus = tipusRaw.trim().toLowerCase();
        String valor = getValor(fila, 4);
        switch (tipus) {
            case "respostatext":
            case "text":
                return new RespostaText(idPregunta, valor);
            case "respostanum":
            case "num":
            case "numerica":
                return valor.isEmpty()
                        ? new RespostaNum(idPregunta, null)
                        : new RespostaNum(idPregunta, Double.parseDouble(valor));
            case "respostaselecciounica":
            case "seleccio_unica":
                return new RespostaSeleccioUnica(idPregunta, valor);
            case "respostaselecciomultiple":
            case "seleccio_multiple":
                return new RespostaSeleccioMultiple(idPregunta, parseOpcions(valor));
            default:
                throw new IllegalArgumentException("Tipus de resposta desconegut: " + tipusRaw);
        }
    }

    /**
     * Valida totes les respostes importades per assegurar que compleixen amb els
     * requisits de les preguntes (obligatorietat, límits, rangs, etc.).
     */
    private void validarRespostesImportades(Map<String, Map<String, RespostaEnquesta>> respostesAValidar) {
        List<String> errors = new ArrayList<>();
        for (Map.Entry<String, Map<String, RespostaEnquesta>> entry : respostesAValidar.entrySet()) {
            String idEnquesta = entry.getKey();
            Map<String, RespostaEnquesta> mapaRespostes = entry.getValue();
            for (Map.Entry<String, RespostaEnquesta> respostaEntry : mapaRespostes.entrySet()) {
                String idResposta = respostaEntry.getKey();
                RespostaEnquesta resposta = respostaEntry.getValue();
                try {
                    resposta.validarRespostaEnquesta();
                } catch (IllegalStateException | IllegalArgumentException e) {
                    errors.add(String.format("Enquesta '%s', Resposta '%s': %s", 
                        idEnquesta, idResposta, e.getMessage()));
                }
            }
        }
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(
                "S'han trobat " + errors.size() + " error(s) en validar les respostes importades:\n" +
                String.join("\n", errors));
        }
    }

    /**
     * Crea una còpia superficial de totes les respostes carregades.
     */
    private Map<String, Map<String, RespostaEnquesta>> copiarRespostes() {
        Map<String, Map<String, RespostaEnquesta>> copia = new LinkedHashMap<>();
        for (Map.Entry<String, Map<String, RespostaEnquesta>> entry : respostes.entrySet()) {
            copia.put(entry.getKey(), new LinkedHashMap<>(entry.getValue()));
        }
        return copia;
    }

    /**
     * Obté el mapa mutable associat a una enquesta, inicialitzant-lo si cal.
     */
    private Map<String, RespostaEnquesta> mapaPerEnquesta(String idEnquesta) {
        Map<String, RespostaEnquesta> mapa = respostes.get(idEnquesta);
        if (mapa == null) {
            ctrlEnquesta.obtenirEnquesta(idEnquesta);
            mapa = new LinkedHashMap<>();
            respostes.put(idEnquesta, mapa);
        }
        return mapa;
    }

    /**
     * Accedeix a un valor de la fila retornant buit si l'índex és fora de rang.
     */
    private static String getValor(List<String> fila, int index) {
        return index >= fila.size() ? "" : fila.get(index);
    }

    /**
     * Serialitza opcions múltiples separant-les amb ``|`` i escapant caràcters
     * sensibles.
     */
    private static String encodeOpcions(Set<String> opcions) {
        List<String> escapades = new ArrayList<>();
        for (String opcio : opcions) {
            String neta = opcio.replace("\\", "\\\\").replace("|", "\\|");
            escapades.add(neta);
        }
        return String.join("|", escapades);
    }

    /**
     * Descodifica l'string produït per {@link #encodeOpcions} a un conjunt.
     */
    private static Set<String> parseOpcions(String valor) {
        Set<String> result = new LinkedHashSet<>();
        if (valor == null || valor.isEmpty()) {
            return result;
        }
        StringBuilder actual = new StringBuilder();
        boolean escapant = false;
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            if (escapant) {
                actual.append(c);
                escapant = false;
            } else if (c == '\\') {
                escapant = true;
            } else if (c == '|') {
                result.add(actual.toString());
                actual.setLength(0);
            } else {
                actual.append(c);
            }
        }
        result.add(actual.toString());
        return result;
    }

    /**
     * Genera un identificador pseudoaleatori per a una resposta.
     */
    private String generarIdResposta() {
        return "RESP-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase(Locale.ROOT);
    }
}
