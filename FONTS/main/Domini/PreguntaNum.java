package Domini;

/**
 * Pregunta numèrica amb rang definit.
 */
public class PreguntaNum extends Pregunta {
    private double valorMin;
    private double valorMax;

    /**
     * Construeix una pregunta numèrica amb el rang especificat.
     */
    public PreguntaNum(String id, String enunciat, boolean obligatoria, double valorMin, double valorMax) {
        super(id, enunciat, obligatoria);
        definirRang(valorMin, valorMax);
    }

    /**
     * @return límit inferior permès
     */
    public double getValorMin() {
        return valorMin;
    }

    /**
     * @return límit superior permès
     */
    public double getValorMax() {
        return valorMax;
    }

    /**
     * Defineix el rang acceptable per a la resposta.
     */
    public void definirRang(double valorMin, double valorMax) {
        if (valorMin > valorMax) {
            throw new IllegalArgumentException("El mínim no pot ser superior al màxim");
        }
        this.valorMin = valorMin;
        this.valorMax = valorMax;
    }

    @Override
    /**
     * Verifica que la resposta numèrica estigui dins els límits.
     */
    public void validarRespostaPregunta(RespostaPregunta resposta) {
        validarRespostaBasica(resposta, RespostaNum.class);
        RespostaNum respostaNum = (RespostaNum) resposta;
        if (respostaNum.esBuida()) {
            if (isObligatoria()) {
                throw new IllegalArgumentException("La resposta numèrica és obligatòria");
            }
            return;
        }
        double valor = respostaNum.getValorResposta();
        if (valor < valorMin || valor > valorMax) {
            throw new IllegalArgumentException("La resposta surt del rang permès");
        }
    }

    @Override
    /**
     * Calcula la diferència relativa a l'amplada del rang.
     */
    protected double calcularDistanciaInterna(RespostaPregunta respostaA, RespostaPregunta respostaB) {
        RespostaNum primera = (RespostaNum) respostaA;
        RespostaNum segona = (RespostaNum) respostaB;
        Double valorA = primera.getValorResposta();
        Double valorB = segona.getValorResposta();
        if (valorA == null && valorB == null) {
            return 0d;
        }
        if (valorA == null || valorB == null) {
            return 1d;
        }
        double rang = valorMax - valorMin;
        if (rang == 0d) {
            return Math.min(1d, Math.abs(valorA - valorB));
        }
        double distancia = Math.abs(valorA - valorB) / rang;
        return Math.min(1d, distancia);
    }
}
