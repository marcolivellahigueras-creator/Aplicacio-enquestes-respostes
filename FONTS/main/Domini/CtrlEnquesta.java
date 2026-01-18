package Domini;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Controlador encarregat de gestionar enquestes.
 * NO té dependències de la capa de Persistència.
 */
public class CtrlEnquesta {
    private final Map<String, Enquesta> enquestes;

    /**
     * Inicialitza el controlador mantenint les enquestes en memòria.
     */
    public CtrlEnquesta() {
        this.enquestes = new LinkedHashMap<>();
    }

    /**
     * Dona d'alta una nova enquesta.
     */
    public Enquesta crearEnquesta(String id, String titol, String descripcio) {
        String definitiu = (id == null || id.isBlank()) ? generarId("ENQ") : id.trim();
        if (enquestes.containsKey(definitiu)) {
            throw new IllegalArgumentException("Ja existeix una enquesta amb id " + definitiu);
        }
        Enquesta enquesta = new Enquesta(definitiu, titol, descripcio);
        enquestes.put(enquesta.getId(), enquesta);
        return enquesta;
    }

    /**
     * Genera un identificador aleatori per a enquestes.
     */
    public String generarIdEnquesta() {
        return generarId("ENQ");
    }

    /**
     * Elimina una enquesta existent pel seu identificador.
     */
    public void eliminarEnquesta(String id) {
        if (enquestes.remove(id) == null) {
            throw new IllegalArgumentException("No existeix l'enquesta amb id " + id);
        }
    }

    /**
     * Recupera una enquesta, llançant excepció si no existeix.
     */
    public Enquesta obtenirEnquesta(String id) {
        Enquesta enquesta = enquestes.get(id);
        if (enquesta == null) {
            throw new IllegalArgumentException("No existeix l'enquesta amb id " + id);
        }
        return enquesta;
    }

    /**
     * Retorna totes les enquestes en format immutable.
     */
    public List<Enquesta> llistarEnquestes() {
        return Collections.unmodifiableList(new ArrayList<>(enquestes.values()));
    }

    /**
     * Afegeix una pregunta a una enquesta concreta.
     */
    public void afegirPregunta(String idEnquesta, Pregunta pregunta) {
        obtenirEnquesta(idEnquesta).afegirPregunta(pregunta);
    }

    /**
     * Modifica una pregunta existent d'una enquesta.
     */
    public void modificarPregunta(String idEnquesta, Pregunta pregunta) {
        obtenirEnquesta(idEnquesta).modificarPregunta(pregunta);
    }

    /**
     * Importa enquestes i preguntes des de dades CSV ja llegides.
     * @param files llista de files CSV (ja llegides per CtrlDomini via CtrlPersistencia)
     * @return nombre d'enquestes importades
     * @throws IllegalArgumentException si les dades no tenen el format esperat
     */
    public int importarEnquestes(List<List<String>> files) {
        if (files.isEmpty()) {
            throw new IllegalArgumentException("El fitxer està buit o no conté dades vàlides");
        }
        Map<String, Enquesta> resultat = new LinkedHashMap<>(enquestes);
        int enquestesAnteriors = resultat.size();
        int filesProcessades = 0;
        for (List<String> fila : files) {
            if (fila.size() < 4) {
                continue;
            }
            String idEnquesta = getValor(fila, 0);
            if (idEnquesta.isEmpty()) {
                continue;
            }
            filesProcessades++;
            Enquesta enquesta = resultat.computeIfAbsent(
                    idEnquesta,
                    id -> new Enquesta(id, getValor(fila, 1), getValor(fila, 2)));
            if (!getValor(fila, 1).isEmpty()) {
                enquesta.setTitol(getValor(fila, 1));
            }
            if (!getValor(fila, 2).isEmpty()) {
                enquesta.setDescripcio(getValor(fila, 2));
            }
            String idPregunta = getValor(fila, 3);
            if (idPregunta.isEmpty()) {
                continue;
            }
            String tipusRaw = getValor(fila, 4);
            if (tipusRaw.isEmpty()) {
                continue;
            }
            Pregunta pregunta = reconstruirPregunta(tipusRaw, fila);
            String pesRaw = getValor(fila, 10);
            if (!pesRaw.isEmpty()) {
                try {
                    pregunta.setPes(Double.parseDouble(pesRaw));
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Pes de la pregunta no vàlid", e);
                }
            }
            inserirOUActualitzar(enquesta, pregunta);
        }
        if (filesProcessades == 0) {
            throw new IllegalArgumentException("El fitxer no conté dades en el format esperat.\n" +
                "Format esperat: idEnquesta, titol, descripcio, idPregunta, tipus, ...");
        }
        enquestes.clear();
        enquestes.putAll(resultat);
        return resultat.size() - enquestesAnteriors;
    }

    /**
     * Exporta totes les enquestes a format CSV (llista de files).
     * @return llista de files per escriure al fitxer CSV
     */
    public List<List<String>> exportarEnquestes() {
        List<List<String>> files = new ArrayList<>();
        for (Enquesta enquesta : enquestes.values()) {
            List<Pregunta> preguntes = enquesta.getPreguntes();
            if (preguntes.isEmpty()) {
                files.add(serialitzarSensePreguntes(enquesta));
            } else {
                for (Pregunta pregunta : preguntes) {
                    files.add(serialitzarPregunta(enquesta, pregunta));
                }
            }
        }
        return files;
    }

    /**
     * Insereix la pregunta si no existeix o l'actualitza si ja en troba una amb
     * el mateix id.
     */
    private void inserirOUActualitzar(Enquesta enquesta, Pregunta pregunta) {
        boolean existeix = enquesta.getPreguntes().stream()
                .anyMatch(p -> p.getId().equals(pregunta.getId()));
        if (existeix) {
            enquesta.modificarPregunta(pregunta);
        } else {
            enquesta.afegirPregunta(pregunta);
        }
    }

    /**
     * Genera un identificador aleatori per a preguntes.
     */
    public String generarIdPregunta() {
        return generarId("Q");
    }

    /**
     * Construeix un identificador pseudoaleatori amb el prefix indicat.
     */
    private String generarId(String prefix) {
        String sufix = UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase(Locale.ROOT);
        return prefix + "-" + sufix;
    }

    /**
     * Reconstrueix una pregunta a partir de la informació trobada a una fila CSV.
     */
    private Pregunta reconstruirPregunta(String tipusRaw, List<String> fila) {
        String idPregunta = getValor(fila, 3);
        String enunciat = getValor(fila, 5);
        boolean obligatoria = Boolean.parseBoolean(getValor(fila, 6));
        String tipusNormalitzat = tipusRaw.trim().toLowerCase(Locale.ROOT);
        switch (tipusNormalitzat) {
            case "preguntatext":
            case "text":
                return new PreguntaText(
                        idPregunta,
                        enunciat,
                        obligatoria,
                        Integer.parseInt(getValor(fila, 7, "280")));
            case "preguntanum":
            case "numerica":
            case "num":
                return new PreguntaNum(
                        idPregunta,
                        enunciat,
                        obligatoria,
                        Double.parseDouble(getValor(fila, 7, "0")),
                        Double.parseDouble(getValor(fila, 8, "1")));
            case "preguntaselecciounica":
            case "seleccio_unica":
            case "seleccio":
                return new PreguntaSeleccioUnica(
                        idPregunta,
                        enunciat,
                        obligatoria,
                        parseOpcions(getValor(fila, 7)),
                        Boolean.parseBoolean(getValor(fila, 8, "false")));
            case "preguntaselecciomultiple":
            case "seleccio_multiple":
            case "multiple":
                return new PreguntaSeleccioMultiple(
                        idPregunta,
                        enunciat,
                        obligatoria,
                        parseOpcions(getValor(fila, 7)),
                        Integer.parseInt(getValor(fila, 8, "1")),
                        Integer.parseInt(getValor(fila, 9, "1")));
            default:
                throw new IllegalArgumentException("Tipus de pregunta desconegut: " + tipusRaw);
        }
    }

    /**
     * Serialitza únicament les metadades d'una enquesta sense preguntes.
     */
    private List<String> serialitzarSensePreguntes(Enquesta enquesta) {
        List<String> fila = inicialitzarFilaBase(enquesta);
        while (fila.size() < 11) {
            fila.add("");
        }
        return fila;
    }

    /**
     * Serialitza una pregunta concreta juntament amb les dades bàsiques de
     * l'enquesta.
     */
    private List<String> serialitzarPregunta(Enquesta enquesta, Pregunta pregunta) {
        List<String> fila = inicialitzarFilaBase(enquesta);
        fila.add(pregunta.getId());
        String tipus = obtenirNomTipus(pregunta);
        fila.add(tipus);
        fila.add(pregunta.getEnunciat());
        fila.add(Boolean.toString(pregunta.isObligatoria()));
        if ("PreguntaText".equals(tipus)) {
            fila.add(Integer.toString(((PreguntaText) pregunta).getNumCaracters()));
        } else if ("PreguntaNum".equals(tipus)) {
            PreguntaNum pn = (PreguntaNum) pregunta;
            fila.add(Double.toString(pn.getValorMin()));
            fila.add(Double.toString(pn.getValorMax()));
        } else if ("PreguntaSeleccioUnica".equals(tipus)) {
            PreguntaSeleccioUnica unica = (PreguntaSeleccioUnica) pregunta;
            fila.add(encodeOpcions(unica.getOpcions()));
            fila.add(Boolean.toString(unica.esOrdenada()));
        } else if ("PreguntaSeleccioMultiple".equals(tipus)) {
            PreguntaSeleccioMultiple pm = (PreguntaSeleccioMultiple) pregunta;
            fila.add(encodeOpcions(pm.getOpcions()));
            fila.add(Integer.toString(pm.getMinOpcions()));
            fila.add(Integer.toString(pm.getMaxOpcions()));
        }
        fila.add(Double.toString(pregunta.getPes()));
        while (fila.size() < 11) {
            fila.add("");
        }
        return fila;
    }

    /**
     * Construeix la part comuna de qualsevol fila (id, títol, descripció).
     */
    private List<String> inicialitzarFilaBase(Enquesta enquesta) {
        List<String> fila = new ArrayList<>();
        fila.add(enquesta.getId());
        fila.add(enquesta.getTitol());
        fila.add(enquesta.getDescripcio());
        return fila;
    }

    /**
     * Retorna el nom de tipus utilitzat en la serialització.
     */
    private String obtenirNomTipus(Pregunta pregunta) {
        if (pregunta instanceof PreguntaText) {
            return PreguntaText.class.getSimpleName();
        } else if (pregunta instanceof PreguntaNum) {
            return PreguntaNum.class.getSimpleName();
        } else if (pregunta instanceof PreguntaSeleccioUnica) {
            return PreguntaSeleccioUnica.class.getSimpleName();
        } else if (pregunta instanceof PreguntaSeleccioMultiple) {
            return PreguntaSeleccioMultiple.class.getSimpleName();
        }
        throw new IllegalArgumentException("Tipus de pregunta desconegut");
    }

    /**
     * Obté un valor d'una posició concreta de la fila, retornant buit si no hi
     * ha dades.
     */
    private static String getValor(List<String> fila, int index) {
        return index >= fila.size() ? "" : fila.get(index);
    }

    /**
     * Igual que {@link #getValor(List, int)} però permet indicar un valor per
     * defecte.
     */
    private static String getValor(List<String> fila, int index, String perDefecte) {
        String valor = getValor(fila, index);
        return valor.isEmpty() ? perDefecte : valor;
    }

    /**
     * Serialitza una llista d'opcions on cada element es separa amb el caràcter
     * ``|`` escapant els caràcters sensibles.
     */
    private static String encodeOpcions(List<String> opcions) {
        List<String> escapades = new ArrayList<>();
        for (String opcio : opcions) {
            String neta = opcio.replace("\\", "\\\\").replace("|", "\\|");
            escapades.add(neta);
        }
        return String.join("|", escapades);
    }

    /**
     * Deserialitza l'string d'opcions codificat per {@link #encodeOpcions}.
     */
    private static List<String> parseOpcions(String valor) {
        List<String> result = new ArrayList<>();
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
}
