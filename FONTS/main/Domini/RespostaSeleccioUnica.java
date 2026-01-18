package Domini;

/**
 * Resposta per a preguntes de selecció única.
 */
public class RespostaSeleccioUnica extends RespostaPregunta {
    private final String opcioMarcada;

    /**
     * Crea una resposta de selecció única, permetent valors buits per opcional.
     */
    public RespostaSeleccioUnica(String idPregunta, String opcioMarcada) {
        super(idPregunta);
        this.opcioMarcada = opcioMarcada == null ? null : opcioMarcada.trim();
    }

    /**
     * @return opció triada o {@code null} si s'ha deixat en blanc
     */
    public String getOpcioMarcada() {
        return opcioMarcada;
    }

    /**
     * Considera buida la resposta quan no s'ha triat cap opció.
     */
    @Override
    public boolean esBuida() {
        return opcioMarcada == null || opcioMarcada.isBlank();
    }
}
