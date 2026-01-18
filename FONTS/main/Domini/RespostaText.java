package Domini;

/**
 * Resposta per a preguntes de text lliure.
 */
public class RespostaText extends RespostaPregunta {
    private final String valorResposta;

    /**
     * Crea una resposta oberta, normalitzant l'espai en blanc.
     */
    public RespostaText(String idPregunta, String valorResposta) {
        super(idPregunta);
        this.valorResposta = valorResposta == null ? "" : valorResposta.trim();
    }

    /**
     * @return text introduït (pot ser buit però no nul)
     */
    public String getValorResposta() {
        return valorResposta;
    }

    /**
     * Considera buida la resposta quan el text queda en blanc.
     */
    @Override
    public boolean esBuida() {
        return valorResposta.isBlank();
    }
}
