package Persistencia;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * Controlador de la capa de persistència.
 * Gestiona totes les operacions de lectura i escriptura de dades.
 * És l'únic punt de comunicació entre la capa de Domini i el sistema de fitxers.
 */
public class CtrlPersistencia {

    /**
     * Constructor del controlador de persistència.
     */
    public CtrlPersistencia() {
        // Constructor buit, la classe CsvUtils és estàtica
    }

    // ==================== OPERACIONS DE LECTURA ====================

    /**
     * Llegeix un fitxer CSV i retorna les dades com a llista de files.
     * Cada fila és una llista de strings representant les columnes.
     *
     * @param path ruta del fitxer CSV a llegir
     * @return llista de files, cadascuna amb la seva llista de columnes
     * @throws IOException si hi ha problemes de lectura
     */
    public List<List<String>> llegirCsv(Path path) throws IOException {
        return CsvUtils.llegir(path);
    }

    /**
     * Llegeix un fitxer CSV des d'una ruta en format String.
     *
     * @param pathStr ruta del fitxer en format string
     * @return llista de files amb les dades
     * @throws IOException si hi ha problemes de lectura
     */
    public List<List<String>> llegirCsv(String pathStr) throws IOException {
        return llegirCsv(Path.of(pathStr));
    }

    // ==================== OPERACIONS D'ESCRIPTURA ====================

    /**
     * Escriu dades a un fitxer CSV.
     *
     * @param path ruta del fitxer CSV de destinació
     * @param files llista de files a escriure, cada fila és una llista de strings
     * @throws IOException si hi ha problemes d'escriptura
     */
    public void escriureCsv(Path path, List<List<String>> files) throws IOException {
        CsvUtils.escriure(path, files);
    }

    /**
     * Escriu dades a un fitxer CSV des d'una ruta en format String.
     *
     * @param pathStr ruta del fitxer en format string
     * @param files llista de files a escriure
     * @throws IOException si hi ha problemes d'escriptura
     */
    public void escriureCsv(String pathStr, List<List<String>> files) throws IOException {
        escriureCsv(Path.of(pathStr), files);
    }

    // ==================== UTILITATS DE PARSING ====================

    /**
     * Parseja una línia CSV i retorna les columnes separades.
     *
     * @param linia línia CSV a parsejar
     * @return llista de columnes
     */
    public List<String> parsejarFila(String linia) {
        return CsvUtils.parseRow(linia);
    }

    /**
     * Serialitza una fila de dades a format CSV.
     *
     * @param columnes llista de valors a serialitzar
     * @return string en format CSV
     */
    public String serialitzarFila(List<String> columnes) {
        return CsvUtils.serializeRow(columnes);
    }
}
