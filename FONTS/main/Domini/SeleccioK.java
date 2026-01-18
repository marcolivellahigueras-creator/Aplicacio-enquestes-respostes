package Domini;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Gestiona la selecció automàtica del nombre òptim de clusters (K) 
 * mitjançant el mètode del colze (elbow method).
 * <p>
 * El mètode del colze analitza com evoluciona el SSE (Sum of Squared Errors)
 * en funció de K i detecta el punt on afegir més clusters deixa d'aportar
 * millores significatives.
 * </p>
 * 
 * @see Avaluacio per a les mètriques de qualitat d'un clustering individual
 */
public class SeleccioK {

    private final int millorK;
    private final Clustering clusteringSeleccionat;
    private final Avaluacio avaluacioSeleccionada;
    private final List<Integer> valorsK;
    private final List<Double> valorsSse;
    private final List<Double> valorsVarianca;
    private final double forcaElbow;

    /**
     * Construeix un resultat de selecció de K.
     */
    private SeleccioK(int millorK, Clustering clustering, Avaluacio avaluacio,
                      List<Integer> valorsK, List<Double> valorsSse,
                      List<Double> valorsVarianca, double forcaElbow) {
        this.millorK = millorK;
        this.clusteringSeleccionat = clustering;
        this.avaluacioSeleccionada = avaluacio;
        this.valorsK = Collections.unmodifiableList(new ArrayList<>(valorsK));
        this.valorsSse = Collections.unmodifiableList(new ArrayList<>(valorsSse));
        this.valorsVarianca = Collections.unmodifiableList(new ArrayList<>(valorsVarianca));
        this.forcaElbow = forcaElbow;
    }

    // ==================== FACTORY METHODS ====================

    /**
     * Construeix el resultat del mètode del colze a partir de les proves realitzades.
     * <p>
     * Analitza els SSE de cada K i detecta automàticament el colze òptim.
     * </p>
     *
     * @param valorsK valors de K analitzats
     * @param valorsSse SSE global associat a cada K
     * @param clusterings resultats de clustering per a cada K
     * @param avaluacions mètriques calculades per a cada clustering
     * @return resultat amb el millor K detectat i totes les dades del procés
     * @throws IllegalArgumentException si els paràmetres són invàlids
     */
    public static SeleccioK detectar(List<Integer> valorsK, List<Double> valorsSse,
                                      List<Clustering> clusterings, List<Avaluacio> avaluacions) {
        validarParametres(valorsK, valorsSse, clusterings, avaluacions);

        ElbowResult elbow = detectarElbow(valorsK, valorsSse);
        List<Double> variancies = calcularVariancies(valorsSse);

        Clustering clustering = Objects.requireNonNull(clusterings.get(elbow.index), "clustering");
        Avaluacio avaluacio = Objects.requireNonNull(avaluacions.get(elbow.index), "avaluacio");
        int millorK = valorsK.get(elbow.index);

        return new SeleccioK(millorK, clustering, avaluacio, valorsK, valorsSse, variancies, elbow.forca);
    }

    /**
     * Crea un resultat de selecció de K de forma manual (sense detecció automàtica).
     *
     * @param millorK valor de K seleccionat
     * @param clustering clustering corresponent
     * @param avaluacio avaluació corresponent
     * @param valorsK llista dels K provats
     * @param valorsSse valors de SSE per cada K
     * @return resultat amb les dades proporcionades
     */
    public static SeleccioK crear(int millorK, Clustering clustering, Avaluacio avaluacio,
                                   List<Integer> valorsK, List<Double> valorsSse) {
        Objects.requireNonNull(clustering, "clustering");
        Objects.requireNonNull(avaluacio, "avaluacio");
        Objects.requireNonNull(valorsK, "valorsK");
        Objects.requireNonNull(valorsSse, "valorsSse");

        List<Double> variancies = calcularVariancies(valorsSse);
        double forca = calcularForcaElbow(valorsK, valorsSse, millorK);

        return new SeleccioK(millorK, clustering, avaluacio, valorsK, valorsSse, variancies, forca);
    }

    // ==================== GETTERS ====================

    /**
     * Retorna el millor valor de K detectat.
     *
     * @return millor valor de K
     */
    public int getMillorK() {
        return millorK;
    }

    /**
     * Recupera el clustering associat al millor K.
     *
     * @return clustering seleccionat
     */
    public Clustering getClusteringSeleccionat() {
        return clusteringSeleccionat;
    }

    /**
     * Recupera l'avaluació associada al millor K.
     *
     * @return avaluació seleccionada
     */
    public Avaluacio getAvaluacioSeleccionada() {
        return avaluacioSeleccionada;
    }

    /**
     * Llista tots els valors de K provats.
     *
     * @return llista immutable de valors K
     */
    public List<Integer> getValorsK() {
        return valorsK;
    }

    /**
     * Proporciona els SSE globals per a cada K provat.
     *
     * @return llista immutable de SSE
     */
    public List<Double> getValorsSse() {
        return valorsSse;
    }

    /**
     * Recupera la variança explicada per a cada K.
     *
     * @return llista immutable de variàncies
     */
    public List<Double> getValorsVarianca() {
        return valorsVarianca;
    }

    /**
     * Obté la força geomètrica del colze detectat.
     * <p>
     * Un valor més alt indica un colze més pronunciat i, per tant,
     * una elecció de K més clara.
     * </p>
     *
     * @return força del colze (0 si no s'ha detectat colze clar)
     */
    public double getForcaElbow() {
        return forcaElbow;
    }

    // ==================== MÈTODES D'ANÀLISI ====================

    /**
     * Indica si la variància explicada per al millor K supera un llindar.
     *
     * @param llindar valor mínim de variança explicada acceptable
     * @return {@code true} si la variància supera el llindar
     */
    public boolean teMilloraSignificativa(double llindar) {
        if (valorsVarianca.isEmpty()) {
            return false;
        }
        int index = valorsK.indexOf(millorK);
        if (index < 0) {
            return false;
        }
        return valorsVarianca.get(index) >= llindar;
    }

    /**
     * Genera un informe textual del procés de selecció.
     *
     * @return informe multilínia
     */
    public String generarInforme() {
        String nl = System.lineSeparator();
        StringBuilder sb = new StringBuilder();
        
        sb.append("════════════════════════════════════════").append(nl);
        sb.append("     SELECCIÓ AUTOMÀTICA DE K           ").append(nl);
        sb.append("════════════════════════════════════════").append(nl);
        sb.append(String.format("Millor K detectat: %d%n", millorK));
        sb.append(String.format("Força del colze:   %.4f%n", forcaElbow));
        sb.append(nl);
        sb.append("Valors provats:").append(nl);
        
        for (int i = 0; i < valorsK.size(); i++) {
            String marcador = valorsK.get(i) == millorK ? " <-- SELECCIONAT" : "";
            sb.append(String.format("  K=%d: SSE=%.4f, Variança=%.2f%%%s%n",
                    valorsK.get(i), valorsSse.get(i), valorsVarianca.get(i) * 100, marcador));
        }
        
        sb.append("════════════════════════════════════════");
        return sb.toString();
    }

    // ==================== MÈTODES AUXILIARS PRIVATS ====================

    /**
     * Valida els paràmetres d'entrada per a la detecció.
     */
    private static void validarParametres(List<Integer> valorsK, List<Double> valorsSse,
                                           List<Clustering> clusterings, List<Avaluacio> avaluacions) {
        if (clusterings == null || avaluacions == null) {
            throw new IllegalArgumentException("Cal indicar totes les instàncies de clustering i avaluació");
        }
        if (valorsK == null || valorsSse == null) {
            throw new IllegalArgumentException("Cal indicar els valors calculats del mètode del colze");
        }
        if (valorsK.isEmpty()) {
            throw new IllegalArgumentException("Cal indicar com a mínim un valor de K");
        }
        if (valorsSse.size() != valorsK.size()
                || clusterings.size() != valorsK.size()
                || avaluacions.size() != valorsK.size()) {
            throw new IllegalArgumentException("Totes les llistes han de tenir la mateixa mida");
        }
    }

    /**
     * Calcula la variància explicada per cada valor de K.
     */
    private static List<Double> calcularVariancies(List<Double> sses) {
        if (sses.isEmpty()) {
            return Collections.emptyList();
        }

        List<Double> variancies = new ArrayList<>(sses.size());
        double sseBase = sses.get(0);

        for (Double sse : sses) {
            double varianca = sseBase == 0d ? 0d : 1d - (sse / sseBase);
            variancies.add(varianca);
        }

        return variancies;
    }

    /**
     * Detecta el punt de colze en la corba SSE vs K.
     */
    private static ElbowResult detectarElbow(List<Integer> valorsK, List<Double> sses) {
        if (valorsK.size() == 1) {
            return new ElbowResult(0, 0d);
        }

        if (valorsK.size() == 2) {
            int millor = sses.get(1) < sses.get(0) ? 1 : 0;
            double forca = Math.abs(sses.get(1) - sses.get(0));
            return new ElbowResult(millor, forca);
        }

        // Cas general: busquem el punt més lluny de la línia recta
        int millorIndex = 0;
        double millorForca = -1d;

        for (int i = 0; i < valorsK.size(); i++) {
            double forca = calcularForcaElbow(valorsK, sses, valorsK.get(i));
            if (forca > millorForca) {
                millorForca = forca;
                millorIndex = i;
            }
        }

        // Si cap punt destaca, agafem el K amb menys SSE
        if (millorForca <= 0d) {
            millorIndex = trobarIndexMinSse(sses);
            millorForca = 0d;
        }

        return new ElbowResult(millorIndex, millorForca);
    }

    /**
     * Calcula la força geomètrica del colze en un punt determinat.
     * <p>
     * Utilitza la distància perpendicular del punt a la línia que connecta
     * el primer i l'últim valor de la corba SSE.
     * </p>
     */
    private static double calcularForcaElbow(List<Integer> valorsK, List<Double> sses, int k) {
        if (valorsK == null || sses == null || valorsK.size() != sses.size() || valorsK.isEmpty()) {
            return 0d;
        }

        int index = valorsK.indexOf(k);
        if (index < 0) {
            return 0d;
        }

        if (valorsK.size() == 1) {
            return 0d;
        }
        if (valorsK.size() == 2) {
            return Math.abs(sses.get(index) - sses.get(0));
        }

        // Normalitzem les coordenades
        NormalitzacioRangs rangs = calcularRangs(valorsK, sses);
        if (rangs.rangK == 0d) {
            return 0d;
        }

        // Coordenades normalitzades dels extrems
        double startX = 0d;
        double startY = rangs.normalitzarSse(sses.get(0));
        double endX = rangs.normalitzarK(valorsK.get(valorsK.size() - 1));
        double endY = rangs.normalitzarSse(sses.get(sses.size() - 1));

        // Longitud de la línia
        double longitudLinia = Math.hypot(endY - startY, endX - startX);
        if (longitudLinia == 0d) {
            return 0d;
        }

        // Coordenades del punt actual
        double x = rangs.normalitzarK(valorsK.get(index));
        double y = rangs.normalitzarSse(sses.get(index));

        // Distància perpendicular del punt a la línia
        return Math.abs((endY - startY) * x - (endX - startX) * y 
                       + endX * startY - endY * startX) / longitudLinia;
    }

    /**
     * Calcula els rangs per a la normalització.
     */
    private static NormalitzacioRangs calcularRangs(List<Integer> valorsK, List<Double> sses) {
        double minK = valorsK.get(0);
        double maxK = valorsK.get(valorsK.size() - 1);
        double minSse = Double.MAX_VALUE;
        double maxSse = -Double.MAX_VALUE;

        for (double sse : sses) {
            minSse = Math.min(minSse, sse);
            maxSse = Math.max(maxSse, sse);
        }

        return new NormalitzacioRangs(minK, maxK, minSse, maxSse);
    }

    /**
     * Troba l'índex amb el SSE mínim.
     */
    private static int trobarIndexMinSse(List<Double> sses) {
        int millor = 0;
        double valor = sses.get(0);

        for (int i = 1; i < sses.size(); i++) {
            if (sses.get(i) < valor) {
                valor = sses.get(i);
                millor = i;
            }
        }

        return millor;
    }

    // ==================== CLASSES INTERNES ====================

    /**
     * Resultat de la detecció del colze.
     */
    private static class ElbowResult {
        final int index;
        final double forca;

        ElbowResult(int index, double forca) {
            this.index = index;
            this.forca = forca;
        }
    }

    /**
     * Rangs per a la normalització de coordenades.
     */
    private static class NormalitzacioRangs {
        final double minK;
        final double rangK;
        final double minSse;
        final double rangSse;

        NormalitzacioRangs(double minK, double maxK, double minSse, double maxSse) {
            this.minK = minK;
            this.rangK = maxK - minK;
            this.minSse = minSse;
            this.rangSse = maxSse - minSse;
        }

        double normalitzarK(double k) {
            return rangK == 0d ? 0d : (k - minK) / rangK;
        }

        double normalitzarSse(double sse) {
            return rangSse == 0d ? 0d : (sse - minSse) / rangSse;
        }
    }
}
