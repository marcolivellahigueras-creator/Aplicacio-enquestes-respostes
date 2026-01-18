package Domini;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Representa el punt central d'un conjunt de respostes.
 */
public class Centroide {
    /**
     * Paraules buides en català i castellà que es filtren en l'extracció de paraules semàntiques.
     */
    private static final Set<String> PARAULES_BUIDES;
    
    static {
        Set<String> temp = new LinkedHashSet<>();
        Collections.addAll(temp,
            "el", "la", "els", "les", "un", "una", "uns", "unes",
            "de", "del", "dels", "a", "al", "als", "en", "pel", "pels",
            "i", "o", "per", "amb", "sense", "sobre", "durant",
            "que", "com", "quan", "on", "qui", "qual", "quals",
            "es", "és", "son", "són", "està", "estan", "era", "eren",
            "ser", "estar", "haver", "ha", "han", "he", "hem", "heu",
            "y", "lo", "los", "las", "para", "por", "con", "sin",
            "como", "cuando", "donde", "quien", "cual", "cuales",
            "si", "no", "muy", "más", "menos", "tan", "tanto"
        );
        PARAULES_BUIDES = Collections.unmodifiableSet(temp);
    }
    
    private final Enquesta enquesta;
    private final Map<String, RespostaPregunta> representants;
    private final int midaCluster;

    private Centroide(Enquesta enquesta, Map<String, RespostaPregunta> representants, int midaCluster) {
        this.enquesta = enquesta;
        this.representants = representants;
        this.midaCluster = midaCluster;
    }

    /**
     * Construeix un centroide que representa únicament una resposta d'enquesta.
     *
     * @param resposta resposta que actuarà de centre
     * @return centroide equivalent a la resposta indicada
     */
    public static Centroide desDeResposta(RespostaEnquesta resposta) {
        Objects.requireNonNull(resposta, "Cal proporcionar una resposta");
        List<RespostaEnquesta> membres = new ArrayList<>();
        membres.add(resposta);
        return desDeRespostes(membres);
    }

    /**
     * Calcula el centroide a partir de totes les respostes d'un cluster.
     *
     * @param membres respostes que formen el cluster
     * @return centroide que resumeix el cluster
     */
    public static Centroide desDeRespostes(List<RespostaEnquesta> membres) {
        if (membres == null || membres.isEmpty()) {
            throw new IllegalArgumentException("Cal almenys una resposta per construir un centroide");
        }
        Enquesta enquesta = membres.get(0).getEnquesta();
        for (RespostaEnquesta resposta : membres) {
            if (!enquesta.getId().equals(resposta.getEnquesta().getId())) {
                throw new IllegalArgumentException("Totes les respostes han de ser de la mateixa enquesta");
            }
        }
        Map<String, RespostaPregunta> representants = construirRepresentants(enquesta, membres);
        return new Centroide(enquesta, representants, membres.size());
    }

    /**
     * Mesura la distància entre el centroide i una resposta concreta.
     *
     * @param resposta resposta a comparar
     * @return distància normalitzada tenint en compte els pesos de les preguntes
     */
    public double distancia(RespostaEnquesta resposta) {
        validarEnquesta(resposta.getEnquesta());
        return calcularDistancia(resposta.getRespostes());
    }

    /**
     * Mesura la distància entre dos centroides de la mateixa enquesta.
     *
     * @param altre centroide amb el qual comparar aquesta instància
     * @return distància normalitzada entre els dos centroides
     */
    public double distancia(Centroide altre) {
        validarEnquesta(altre.enquesta);
        return calcularDistancia(altre.representants);
    }

    /**
     * Indica quantes respostes originals han generat el centroide.
     *
     * @return nombre de respostes que formen el cluster
     */
    public int getMidaCluster() {
        return midaCluster;
    }

    /**
     * Retorna l'enquesta d'origen del centroide.
     *
     * @return enquesta de referència
     */
    public Enquesta getEnquesta() {
        return enquesta;
    }

    /**
     * Proporciona les respostes representatives calculades per a cada pregunta.
     *
     * @return mapa immutable amb el representant de cada pregunta
     */
    public Map<String, RespostaPregunta> getRepresentants() {
        return Collections.unmodifiableMap(representants);
    }

    private double calcularDistancia(Map<String, RespostaPregunta> respostesComparacio) {
        double sumaPesada = 0d;
        double sumaPesos = 0d;
        for (Pregunta pregunta : enquesta.getPreguntes()) {
            double pes = pregunta.getPes();
            if (pes <= 0d) {
                continue;
            }
            RespostaPregunta centroid = representants.get(pregunta.getId());
            RespostaPregunta comparacio = respostesComparacio.get(pregunta.getId());
            double distancia = pregunta.calcularDistancia(centroid, comparacio);
            sumaPesada += pes * distancia;
            sumaPesos += pes;
        }
        return sumaPesos == 0d ? 0d : sumaPesada / sumaPesos;
    }

    private void validarEnquesta(Enquesta altra) {
        if (!enquesta.getId().equals(altra.getId())) {
            throw new IllegalArgumentException("El centroide només pot operar amb la mateixa enquesta");
        }
    }

        /**
         * Calcula quin representant correspon a cada pregunta de l'enquesta.
         */
        private static Map<String, RespostaPregunta> construirRepresentants(
            Enquesta enquesta,
            List<RespostaEnquesta> membres) {
        Map<String, RespostaPregunta> resultat = new LinkedHashMap<>();
        for (Pregunta pregunta : enquesta.getPreguntes()) {
            RespostaPregunta representant = construirRepresentantPregunta(pregunta, membres);
            resultat.put(pregunta.getId(), representant);
        }
        return resultat;
    }

    /**
     * Deriva cap al constructor específic segons el tipus de pregunta.
     */
    private static RespostaPregunta construirRepresentantPregunta(Pregunta pregunta, List<RespostaEnquesta> membres) {
        if (pregunta instanceof PreguntaNum) {
            return construirRepresentantNumeric((PreguntaNum) pregunta, membres);
        } else if (pregunta instanceof PreguntaSeleccioUnica) {
            return construirRepresentantSeleccioUnica((PreguntaSeleccioUnica) pregunta, membres);
        } else if (pregunta instanceof PreguntaSeleccioMultiple) {
            return construirRepresentantSeleccioMultiple((PreguntaSeleccioMultiple) pregunta, membres);
        } else if (pregunta instanceof PreguntaText) {
            return construirRepresentantText((PreguntaText) pregunta, membres);
        }
        return null;
    }

    /**
     * Calcula el valor mitjà per a preguntes numèriques.
     */
    private static RespostaPregunta construirRepresentantNumeric(PreguntaNum pregunta, List<RespostaEnquesta> membres) {
        double suma = 0d;
        int comptador = 0;
        for (RespostaEnquesta resposta : membres) {
            RespostaPregunta rp = resposta.obtenirResposta(pregunta.getId());
            if (rp instanceof RespostaNum) {
                Double valor = ((RespostaNum) rp).getValorResposta();
                if (valor != null) {
                    suma += valor;
                    comptador++;
                }
            }
        }
        if (comptador == 0) {
            return null;
        }
        return new RespostaNum(pregunta.getId(), suma / comptador);
    }

        /**
         * Selecciona l'opció més freqüent dins d'un cluster per a preguntes d'opció única.
         */
        private static RespostaPregunta construirRepresentantSeleccioUnica(
            PreguntaSeleccioUnica pregunta,
            List<RespostaEnquesta> membres) {
        Map<String, Integer> comptadors = new LinkedHashMap<>();
        for (String opcio : pregunta.getOpcions()) {
            comptadors.put(opcio, 0);
        }
        for (RespostaEnquesta resposta : membres) {
            RespostaPregunta rp = resposta.obtenirResposta(pregunta.getId());
            if (rp instanceof RespostaSeleccioUnica) {
                String opcio = ((RespostaSeleccioUnica) rp).getOpcioMarcada();
                if (opcio != null && !opcio.isBlank() && comptadors.containsKey(opcio)) {
                    comptadors.computeIfPresent(opcio, (k, v) -> v + 1);
                }
            }
        }
        String millor = null;
        int millorFreq = 0;
        for (String opcio : pregunta.getOpcions()) {
            int freq = comptadors.getOrDefault(opcio, 0);
            if (freq > millorFreq) {
                millorFreq = freq;
                millor = opcio;
            }
        }
        return millorFreq == 0 ? null : new RespostaSeleccioUnica(pregunta.getId(), millor);
    }

        /**
         * Construeix una resposta de selecció múltiple tenint en compte les opcions més
         * escollides dins del cluster.
         */
        private static RespostaPregunta construirRepresentantSeleccioMultiple(
            PreguntaSeleccioMultiple pregunta,
            List<RespostaEnquesta> membres) {
        Map<String, Integer> comptadors = new LinkedHashMap<>();
        for (String opcio : pregunta.getOpcions()) {
            comptadors.put(opcio, 0);
        }
        for (RespostaEnquesta resposta : membres) {
            RespostaPregunta rp = resposta.obtenirResposta(pregunta.getId());
            if (rp instanceof RespostaSeleccioMultiple) {
                for (String opcio : ((RespostaSeleccioMultiple) rp).getOpcionsMarcades()) {
                    if (comptadors.containsKey(opcio)) {
                        comptadors.computeIfPresent(opcio, (k, v) -> v + 1);
                    }
                }
            }
        }
        List<Map.Entry<String, Integer>> entrades = new ArrayList<>(comptadors.entrySet());
        entrades.sort((a, b) -> {
            int comparacio = Integer.compare(b.getValue(), a.getValue());
            if (comparacio != 0) {
                return comparacio;
            }
            return Integer.compare(pregunta.getOpcions().indexOf(a.getKey()), pregunta.getOpcions().indexOf(b.getKey()));
        });
        long disponibles = entrades.stream().filter(e -> e.getValue() > 0).count();
        if (disponibles == 0 || disponibles < pregunta.getMinOpcions()) {
            return null;
        }
        int aSeleccionar = (int) Math.min(pregunta.getMaxOpcions(), disponibles);
        Set<String> opcionsSeleccionades = new LinkedHashSet<>();
        for (Map.Entry<String, Integer> entry : entrades) {
            if (entry.getValue() <= 0) {
                break;
            }
            opcionsSeleccionades.add(entry.getKey());
            if (opcionsSeleccionades.size() == aSeleccionar) {
                break;
            }
        }
        if (opcionsSeleccionades.size() < pregunta.getMinOpcions()) {
            return null;
        }
        return new RespostaSeleccioMultiple(pregunta.getId(), opcionsSeleccionades);
    }

    /**
     * Construeix un text representatiu basant-se en les paraules amb significat
     * semàntic més freqüents dins del cluster.
     */
    private static RespostaPregunta construirRepresentantText(
        PreguntaText pregunta,
        List<RespostaEnquesta> membres) {
        Map<String, Integer> frequenciesParaules = new LinkedHashMap<>();
        
        // Comptar freqüència de paraules amb significat semàntic
        for (RespostaEnquesta resposta : membres) {
            RespostaPregunta rp = resposta.obtenirResposta(pregunta.getId());
            if (rp instanceof RespostaText) {
                String valor = ((RespostaText) rp).getValorResposta();
                if (!valor.isBlank()) {
                    // Extreure paraules amb significat semàntic
                    List<String> paraules = extraureParaulesSemantiques(valor);
                    for (String paraula : paraules) {
                        frequenciesParaules.merge(paraula, 1, Integer::sum);
                    }
                }
            }
        }
        
        if (frequenciesParaules.isEmpty()) {
            return null;
        }
        
        // Construir text amb les paraules més freqüents
        String textRepresentatiu = construirTextDesDeFrequencies(frequenciesParaules);
        return new RespostaText(pregunta.getId(), textRepresentatiu);
    }
    
    /**
     * Extreu paraules amb significat semàntic d'un text, filtrant paraules buides.
     */
    private static List<String> extraureParaulesSemantiques(String text) {
        List<String> paraules = new ArrayList<>();
        // Separar per espais i puntuació
        String[] tokens = text.toLowerCase()
            .replaceAll("[.,;:!?¿¡()\\[\\]{}\"']", " ")
            .split("\\s+");
        
        for (String token : tokens) {
            String paraula = token.trim();
            // Filtrar paraules buides i paraules massa curtes
            if (!paraula.isEmpty() && 
                paraula.length() > 2 && 
                !PARAULES_BUIDES.contains(paraula)) {
                paraules.add(paraula);
            }
        }
        
        return paraules;
    }
    
    /**
     * Construeix un text representatiu a partir de la paraula més freqüent.
     */
    private static String construirTextDesDeFrequencies(Map<String, Integer> frequencies) {
        // Trobar la paraula amb màxima freqüència
        String paraulaMaxFreq = null;
        int maxFreq = 0;
        
        for (Map.Entry<String, Integer> entry : frequencies.entrySet()) {
            if (entry.getValue() > maxFreq) {
                maxFreq = entry.getValue();
                paraulaMaxFreq = entry.getKey();
            }
        }
        
        return paraulaMaxFreq != null ? paraulaMaxFreq : "";
    }
}
