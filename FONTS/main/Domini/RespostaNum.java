package Domini;

/**
 * Resposta numèrica.
 */
public class RespostaNum extends RespostaPregunta {
    private final Double valorResposta;

    /**
     * Crea una resposta numèrica, permetent valors nuls per indicar absència.
     */
    public RespostaNum(String idPregunta, Double valorResposta) {
        super(idPregunta);
        this.valorResposta = valorResposta;
    }

    /**
     * @return valor numèric o {@code null} si no s'ha contestat
     */
    public Double getValorResposta() {
        return valorResposta;
    }

    /**
     * Considera buida la resposta quan no hi ha valor numèric.
     */
    @Override
    public boolean esBuida() {
        return valorResposta == null;
    }
}
