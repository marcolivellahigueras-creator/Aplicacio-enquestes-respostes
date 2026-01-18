package Domini;

/**
 * Pregunta de text lliure.
 */
public class PreguntaText extends Pregunta {
    private int numCaracters;

    /**
     * Crea una pregunta de resposta oberta limitant el nombre de caràcters.
     */
    public PreguntaText(String id, String enunciat, boolean obligatoria, int numCaracters) {
        super(id, enunciat, obligatoria);
        setNumCaracters(numCaracters);
    }

    /**
     * @return màxim de caràcters permesos
     */
    public int getNumCaracters() {
        return numCaracters;
    }

    /**
     * Defineix el límit de caràcters acceptats.
     */
    public void setNumCaracters(int numCaracters) {
        if (numCaracters <= 0) {
            throw new IllegalArgumentException("El nombre màxim de caràcters ha de ser positiu");
        }
        this.numCaracters = numCaracters;
    }

    /**
     * Valida que la resposta compleixi el límit de longitud i l'obligatorietat.
     */
    @Override
    public void validarRespostaPregunta(RespostaPregunta resposta) {
        validarRespostaBasica(resposta, RespostaText.class);
        RespostaText respostaText = (RespostaText) resposta;
        if (respostaText.esBuida() && isObligatoria()) {
            throw new IllegalArgumentException("La resposta és obligatòria");
        }
        if (respostaText.getValorResposta().length() > numCaracters) {
            throw new IllegalArgumentException("La resposta supera el límit de caràcters");
        }
    }

    /**
     * Normalitza la distància d'edició tenint en compte diferències de longitud.
     */
    @Override
    protected double calcularDistanciaInterna(RespostaPregunta respostaA, RespostaPregunta respostaB) {
        RespostaText primera = (RespostaText) respostaA;
        RespostaText segona = (RespostaText) respostaB;
        String valorA = primera.getValorResposta();
        String valorB = segona.getValorResposta();
        if (valorA.isEmpty() && valorB.isEmpty()) {
            return 0d;
        }
        int longitudMaxima = Math.max(valorA.length(), valorB.length());
        int diferenciaLongituds = Math.abs(valorA.length() - valorB.length());
        int denominador = longitudMaxima - diferenciaLongituds;
        int distanciaLev = calcularLevenshtein(valorA, valorB);
        if (denominador <= 0) {
            return longitudMaxima == 0 ? 0d : 1d;
        }
        double normalitzada = (double) (distanciaLev - diferenciaLongituds) / denominador;
        return Math.min(1d, Math.max(0d, normalitzada));
    }

    /**
     * Implementa la distància de Levenshtein entre dues cadenes.
     */
    private int calcularLevenshtein(String origen, String desti) {
        int[][] dp = new int[origen.length() + 1][desti.length() + 1];
        for (int i = 0; i <= origen.length(); i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= desti.length(); j++) {
            dp[0][j] = j;
        }
        for (int i = 1; i <= origen.length(); i++) {
            for (int j = 1; j <= desti.length(); j++) {
                int cost = origen.charAt(i - 1) == desti.charAt(j - 1) ? 0 : 1;
                dp[i][j] = Math.min(
                        Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                        dp[i - 1][j - 1] + cost);
            }
        }
        return dp[origen.length()][desti.length()];
    }
}
