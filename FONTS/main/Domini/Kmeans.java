package Domini;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Implementació bàsica de K-means amb inicialització aleatòria.
 */
public class Kmeans extends Clustering {

    /**
     * Crea una instància de K-means tradicional amb inicialització aleatòria.
     */
    public Kmeans(List<RespostaEnquesta> dades, int k, int maxIteracions, double tolerancia) {
        super(dades, k, maxIteracions, tolerancia);
    }

    /**
     * Selecciona aleatòriament {@code k} respostes com a centroides inicials.
     */
    @Override
    public void inicialitzarCentroides() {
        centroides.clear();
        List<RespostaEnquesta> copia = new java.util.ArrayList<>(dades);
        Collections.shuffle(copia, random);
        Set<String> afegits = new HashSet<>();
        for (RespostaEnquesta resposta : copia) {
            if (afegits.add(resposta.toString())) {
                centroides.add(Centroide.desDeResposta(resposta));
            }
            if (centroides.size() == k) {
                break;
            }
        }
    }
}
