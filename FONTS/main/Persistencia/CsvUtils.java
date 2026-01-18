package Persistencia;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Utilitats bàsiques per llegir i escriure fitxers CSV amb escapament senzill.
 */
public final class CsvUtils {
    private static final char SEPARADOR = ';';
    private static final char ESCAPE = '\\';

    private CsvUtils() {
    }

    /**
     * Llegeix un fitxer CSV i retorna totes les files ja separades per columnes.
     *
     * @param path ruta del fitxer
     * @return llista de files, cadascuna amb la seva llista de columnes
     * @throws IOException si hi ha problemes d'E/S
     */
    public static List<List<String>> llegir(Path path) throws IOException {
        if (!Files.exists(path)) {
            return Collections.emptyList();
        }
        List<List<String>> result = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String linia;
            while ((linia = reader.readLine()) != null) {
                if (linia.isEmpty()) {
                    continue;
                }
                result.add(parseRow(linia));
            }
        }
        return result;
    }

    /**
     * Escriu un conjunt de files en format CSV amb escapament bàsic.
     *
     * @param path ruta on persistir el fitxer
     * @param files col·lecció de files i columnes a escriure
     * @throws IOException si la gravació falla
     */
    public static void escriure(Path path, List<List<String>> files) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (List<String> fila : files) {
                writer.write(serializeRow(fila));
                writer.newLine();
            }
        }
    }

    /**
     * Serialitza una fila en format CSV respectant els caràcters especials.
     *
     * @param columnes valors individuals que formaran la línia
     * @return línia CSV amb els valors escapats
     */
    public static String serializeRow(List<String> columnes) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < columnes.size(); i++) {
            if (i > 0) {
                sb.append(SEPARADOR);
            }
            sb.append(escape(columnes.get(i)));
        }
        return sb.toString();
    }

    /**
     * Divideix una línia CSV influint les cometes i escapes habituals.
     *
     * @param linia cadena llegida del fitxer CSV
     * @return llista de valors recuperats
     */
    public static List<String> parseRow(String linia) {
        List<String> columnes = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean escapant = false;
        for (int i = 0; i < linia.length(); i++) {
            char c = linia.charAt(i);
            if (escapant) {
                actual.append(c);
                escapant = false;
            } else if (c == ESCAPE) {
                escapant = true;
            } else if (c == SEPARADOR) {
                columnes.add(actual.toString());
                actual.setLength(0);
            } else {
                actual.append(c);
            }
        }
        columnes.add(actual.toString());
        return columnes;
    }

    /**
     * Escapa caràcters especials dins d'un camp.
     */
    private static String escape(String valor) {
        if (valor == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (char c : valor.toCharArray()) {
            if (c == SEPARADOR || c == ESCAPE) {
                sb.append(ESCAPE);
            }
            sb.append(c);
        }
        return sb.toString();
    }
}
