package Domini;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Resposta per a preguntes de selecció múltiple.
 */
public class RespostaSeleccioMultiple extends RespostaPregunta {
    private final Set<String> opcionsMarcades;

    /**
     * Crea una resposta de selecció múltiple normalitzant les opcions marcades.
     */
    public RespostaSeleccioMultiple(String idPregunta, Set<String> opcionsMarcades) {
        super(idPregunta);
        if (opcionsMarcades == null) {
            this.opcionsMarcades = new HashSet<>();
        } else {
            Set<String> netes = new HashSet<>();
            for (String opcio : opcionsMarcades) {
                if (opcio != null && !opcio.isBlank()) {
                    netes.add(opcio.trim());
                }
            }
            this.opcionsMarcades = netes;
        }
    }

    /**
     * @return conjunt immutable d'opcions triades
     */
    public Set<String> getOpcionsMarcades() {
        return Collections.unmodifiableSet(opcionsMarcades);
    }

    /**
     * Considera buida la resposta quan no hi ha cap opció marcada.
     */
    @Override
    public boolean esBuida() {
        return opcionsMarcades.isEmpty();
    }
}
