package Domini;

import java.util.List;
import java.util.Random;

/**
 * Inicialització K-means++ per millorar la qualitat dels centroides inicials.
 */
public class KmeansPlusPlus extends Clustering {

    /**
     * Implementa K-means amb inicialització ++ per a centroides més dispersos.
     */
    public KmeansPlusPlus(List<RespostaEnquesta> dades, int k, int maxIteracions, double tolerancia) {
        super(dades, k, maxIteracions, tolerancia);
    }

    /**
     * Tria el primer centroide a l'atzar i la resta ponderant per distància al
     * centre més proper, tal com defineix K-means++.
     */
    @Override
    public void inicialitzarCentroides() {
        centroides.clear();
        Random rnd = random;
        RespostaEnquesta primer = dades.get(rnd.nextInt(dades.size()));
        centroides.add(Centroide.desDeResposta(primer));

        while (centroides.size() < k) {
            double[] distancies = new double[dades.size()];
            double suma = 0d;
            for (int i = 0; i < dades.size(); i++) {
                double distancia = distanciaAlCentroideMesProper(dades.get(i));
                double distanciaQuadrada = distancia * distancia;
                distancies[i] = distanciaQuadrada;
                suma += distanciaQuadrada;
            }
            double llindar = rnd.nextDouble() * suma;
            double acumulat = 0d;
            for (int i = 0; i < dades.size(); i++) {
                acumulat += distancies[i];
                if (acumulat >= llindar) {
                    centroides.add(Centroide.desDeResposta(dades.get(i)));
                    break;
                }
            }
            if (centroides.size() < k && centroides.size() == dades.size()) {
                break;
            }
        }
    }

    /**
     * Calcula la distància al centroide existent més proper.
     */
    private double distanciaAlCentroideMesProper(RespostaEnquesta resposta) {
        double millor = Double.MAX_VALUE;
        for (Centroide centroide : centroides) {
            millor = Math.min(millor, centroide.distancia(resposta));
        }
        return millor;
    }
}
