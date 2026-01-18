package Drivers;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

import Domini.CtrlDomini;
import Domini.CtrlEnquesta;
import Domini.CtrlResposta;
import Domini.CtrlAnalisi;
import Domini.Enquesta;
import Domini.RespostaEnquesta;
import Domini.Pregunta;
import Domini.PreguntaNum;
import Domini.PreguntaText;
import Domini.PreguntaSeleccioUnica;
import Domini.PreguntaSeleccioMultiple;
import Domini.RespostaPregunta;
import Domini.RespostaNum;
import Domini.RespostaText;
import Domini.RespostaSeleccioUnica;
import Domini.RespostaSeleccioMultiple;
import Domini.Avaluacio;
import Domini.Clustering;
import Domini.Centroide;
import Domini.SeleccioK;
import Persistencia.CsvUtils;

/**
 * Driver interactiu que permet provar les funcionalitats principals del domini
 * a través d'un menú interactiu per consola.
 * 
 * NOTA: Aquest driver utilitza directament les classes del Domini ja que és
 * per a proves. No és part de la capa de Presentació.
 */
public class DriverAplicacio {
    private final Scanner scanner;
    private final CtrlDomini ctrlDomini;
    private final CtrlEnquesta ctrlEnquesta;
    private final CtrlResposta ctrlResposta;
    private final CtrlAnalisi ctrlAnalisi;
    private Clustering darrerClustering;
    private String enquestaClustering;
    private Avaluacio darreraAvaluacio;

    /**
     * Construeix el driver carregant el controlador principal del domini.
     */
    public DriverAplicacio() {
        this.scanner = new Scanner(System.in);
        this.ctrlDomini = new CtrlDomini();
        // Creem els controladors directament per al driver de proves
        this.ctrlEnquesta = new CtrlEnquesta();
        this.ctrlResposta = new CtrlResposta(ctrlEnquesta);
        this.ctrlAnalisi = new CtrlAnalisi(ctrlResposta);
    }

    /**
     * Punt d'entrada que permet escollir el menú a executar segons arguments.
     */
    public static void main(String[] args) {
        DriverAplicacio driver = new DriverAplicacio();
        if (args.length == 0) {
            driver.menuPrincipal();
        } else {
            switch (args[0].toLowerCase(Locale.ROOT)) {
                case "enquestes" -> driver.menuEnquestes();
                case "respostes" -> driver.menuRespostes();
                case "analisi" -> driver.menuAnalisi();
                default -> driver.menuPrincipal();
            }
        }
        driver.tancar();
    }

    /**
     * Allibera els recursos d'entrada.
     */
    public void tancar() {
        scanner.close();
    }

    /**
     * Mostra el menú general i deriva als submenús.
     */
    public void menuPrincipal() {
        boolean sortir = false;
        while (!sortir) {
            System.out.println("====================");
            System.out.println("DRIVER PRINCIPAL");
            System.out.println("1. Gestió d'enquestes");
            System.out.println("2. Gestió de respostes");
            System.out.println("3. Analitzar respostes (K-means)");
            System.out.println("0. Sortir");
            int opcio = llegirEnterEnRang("Escull una opció", 0, 3);
            switch (opcio) {
                case 1 -> menuEnquestes();
                case 2 -> menuRespostes();
                case 3 -> menuAnalisi();
                case 0 -> sortir = true;
                default -> System.out.println("Opció no reconeguda");
            }
        }
        System.out.println("Fins aviat!");
    }

    /**
     * Gestiona totes les opcions relacionades amb enquestes.
     */
    public void menuEnquestes() {
        boolean tornar = false;
        while (!tornar) {
            System.out.println("\n--- Gestió d'enquestes ---");
            System.out.println("1. Crear enquesta");
            System.out.println("2. Editar una enquesta existent");
            System.out.println("3. Llistar enquestes");
            System.out.println("4. Importar enquestes des de CSV");
            System.out.println("5. Exportar enquestes a CSV");
            System.out.println("6. Eliminar enquesta");
            System.out.println("7. Importar respostes des de CSV");
            System.out.println("0. Tornar al menú anterior");
            int opcio = llegirEnterEnRang("Escull una opció", 0, 7);
            switch (opcio) {
                case 1 -> crearEnquesta();
                case 2 -> editarEnquesta();
                case 3 -> llistarEnquestes();
                case 4 -> importarEnquestes();
                case 5 -> exportarEnquestes();
                case 6 -> eliminarEnquesta();
                case 7 -> importarRespostes();
                case 0 -> tornar = true;
                default -> System.out.println("Opció no vàlida");
            }
        }
    }

    /**
     * Permet administrar respostes (creació, importació, llistats...).
     */
    public void menuRespostes() {
        boolean tornar = false;
        while (!tornar) {
            boolean senseEnquestes = ctrlEnquesta.llistarEnquestes().isEmpty();
            System.out.println("\n--- Gestió de respostes ---");
            if (senseEnquestes) {
                System.out.println("(Actualment no hi ha cap enquesta carregada)");
            }
            System.out.println("1. Crear resposta per a una enquesta");
            System.out.println("2. Llistar respostes");
            System.out.println("3. Importar respostes des de CSV");
            System.out.println("4. Exportar respostes a CSV");
            System.out.println("5. Importar enquestes des de CSV");
            System.out.println("0. Tornar al menú anterior");
            int opcio = llegirEnterEnRang("Escull una opció", 0, 5);
            switch (opcio) {
                case 1 -> crearResposta();
                case 2 -> llistarRespostes();
                case 3 -> importarRespostes();
                case 4 -> exportarRespostes();
                case 5 -> importarEnquestes();
                case 0 -> tornar = true;
                default -> System.out.println("Opció no vàlida");
            }
        }
    }

    /**
     * Dona accés a l'execució de clustering i anàlisi de resultats.
     */
    public void menuAnalisi() {
        boolean tornar = false;
        while (!tornar) {
            System.out.println("\n--- Clustering i anàlisi ---");
            System.out.println("1. Executar K-means");
            System.out.println("2. Mostrar resultats del darrer clustering");
            System.out.println("3. Exportar últim clustering a CSV");
            System.out.println("4. Seleccionar automàticament k (mètode del colze)");
            System.out.println("5. Importar enquestes des de CSV");
            System.out.println("6. Importar respostes des de CSV");
            System.out.println("0. Tornar al menú anterior");
            int opcio = llegirEnterEnRang("Escull una opció", 0, 6);
            switch (opcio) {
                case 1 -> executarKmeans();
                case 2 -> mostrarDarrerResultat();
                case 3 -> exportarDarrerClustering();
                case 4 -> seleccionarKAutomaticament();
                case 5 -> importarEnquestes();
                case 6 -> importarRespostes();
                case 0 -> tornar = true;
                default -> System.out.println("Opció no vàlida");
            }
        }
    }

    /**
     * Guia l'usuari en la creació d'una nova enquesta i ofereix afegir preguntes.
     */
    private void crearEnquesta() {
        try {
            String titol = llegirText("Títol");
            String descripcio = llegirText("Descripció (opcional)");
            String id = "ENQ_" + System.currentTimeMillis();
            Enquesta enquesta = ctrlEnquesta.crearEnquesta(id, titol, descripcio.isBlank() ? "" : descripcio);
            System.out.printf("Enquesta creada correctament amb id %s.%n", enquesta.getId());
            if (llegirBoolea("Vols afegir preguntes ara")) {
                afegirPreguntesInteractives(enquesta);
            }
        } catch (Exception e) {
            System.out.println("Error en crear l'enquesta: " + e.getMessage());
        }
    }

    /**
     * Permet editar preguntes i metadades d'una enquesta prèviament creada.
     */
    private void editarEnquesta() {
        Enquesta enquesta = seleccionarEnquesta();
        if (enquesta == null) {
            return;
        }
        boolean sortir = false;
        while (!sortir) {
            System.out.printf("%nEditant enquesta %s - %s%n", enquesta.getId(), enquesta.getTitol());
            mostrarResumEnquesta(enquesta);
            System.out.println("1. Afegir preguntes");
            System.out.println("2. Editar una pregunta");
            System.out.println("3. Eliminar una pregunta");
            System.out.println("4. Reordenar preguntes");
            System.out.println("5. Editar títol/descripció");
            System.out.println("0. Finalitzar edició");
            int opcio = llegirEnterEnRang("Escull una opció", 0, 5);
            switch (opcio) {
                case 1 -> afegirPreguntesInteractives(enquesta);
                case 2 -> editarPregunta(enquesta);
                case 3 -> eliminarPregunta(enquesta);
                case 4 -> reordenarPreguntes(enquesta);
                case 5 -> editarMetadadesEnquesta(enquesta);
                case 0 -> sortir = true;
                default -> System.out.println("Opció no reconeguda");
            }
        }
    }

    /**
     * Esborra una enquesta després d'obtenir confirmació de l'usuari.
     */
    private void eliminarEnquesta() {
        Enquesta enquesta = seleccionarEnquesta();
        if (enquesta == null) {
            return;
        }
        boolean confirmat = llegirBoolea("Segur que vols eliminar l'enquesta " + enquesta.getId() + "?");
        if (confirmat) {
            ctrlDomini.eliminarEnquesta(enquesta.getId());
            System.out.println("Enquesta eliminada correctament.");
        }
    }

    /**
     * Selecciona una enquesta mostrant un menú enumerat.
     */
    private Enquesta seleccionarEnquesta() {
        return seleccionarEnquesta("Selecciona una enquesta");
    }

    /**
     * Selecciona una enquesta mostrant les opcions disponibles i retornant-ne l'elecció.
     */
    private Enquesta seleccionarEnquesta(String missatge) {
        List<Enquesta> enquestes = ctrlEnquesta.llistarEnquestes();
        if (enquestes.isEmpty()) {
            System.out.println("No hi ha enquestes disponibles.");
            return null;
        }
        for (int i = 0; i < enquestes.size(); i++) {
            Enquesta enquesta = enquestes.get(i);
            System.out.printf("%d. %s - %s (%d preguntes)%n",
                    i + 1,
                    enquesta.getId(),
                    enquesta.getTitol(),
                    enquesta.getPreguntes().size());
        }
        int index = llegirEnterEnRang(missatge, 1, enquestes.size());
        return enquestes.get(index - 1);
    }

    /**
     * Mostra un resum breu de totes les preguntes d'una enquesta.
     */
    private void mostrarResumEnquesta(Enquesta enquesta) {
        List<Pregunta> preguntes = enquesta.getPreguntes();
        if (preguntes.isEmpty()) {
            System.out.println("(Sense preguntes)");
            return;
        }
        for (int i = 0; i < preguntes.size(); i++) {
            Pregunta pregunta = preguntes.get(i);
            System.out.printf("%d. [%s] %s (obligatòria=%s, pes=%.2f)%n",
                    i + 1,
                    pregunta.getClass().getSimpleName(),
                    pregunta.getEnunciat(),
                    pregunta.isObligatoria() ? "sí" : "no",
                    pregunta.getPes());
        }
    }

    /**
     * Demana repetidament al'usuari informació per afegir noves preguntes.
     */
    private void afegirPreguntesInteractives(Enquesta enquesta) {
        boolean afegint = true;
        while (afegint) {
            System.out.println("Escull el tipus de pregunta:");
            System.out.println("1. Text lliure");
            System.out.println("2. Numèrica");
            System.out.println("3. Selecció única");
            System.out.println("4. Selecció múltiple");
            int tipus = llegirEnterEnRang("Opció", 1, 4);
            Pregunta pregunta = construirPregunta(enquesta, tipus);
            ctrlEnquesta.afegirPregunta(enquesta.getId(), pregunta);
            System.out.println("Pregunta afegida correctament.");
            afegint = llegirBoolea("Vols afegir una altra pregunta?");
        }
    }

    /**
     * Permet escollir una pregunta concreta dins d'una enquesta.
     */
    private Pregunta seleccionarPregunta(Enquesta enquesta) {
        List<Pregunta> preguntes = enquesta.getPreguntes();
        if (preguntes.isEmpty()) {
            System.out.println("Aquesta enquesta no té preguntes.");
            return null;
        }
        mostrarResumEnquesta(enquesta);
        int index = llegirEnterEnRang("Selecciona la pregunta", 1, preguntes.size());
        return preguntes.get(index - 1);
    }

    /**
     * Proporciona opcions per modificar propietats específiques d'una pregunta.
     */
    private void editarPregunta(Enquesta enquesta) {
        Pregunta pregunta = seleccionarPregunta(enquesta);
        if (pregunta == null) {
            return;
        }
        boolean sortir = false;
        while (!sortir) {
            System.out.printf("%nEditant pregunta %s (%s)%n", pregunta.getId(), pregunta.getClass().getSimpleName());
            System.out.println("1. Canviar enunciat");
            System.out.println("2. Canviar obligatorietat");
            System.out.println("3. Canviar pes");
            if (pregunta instanceof PreguntaNum) {
                System.out.println("4. Definir nou rang numèric");
            } else if (pregunta instanceof PreguntaText) {
                System.out.println("4. Definir màxim de caràcters");
            } else if (pregunta instanceof PreguntaSeleccioUnica) {
                System.out.println("4. Gestionar opcions de selecció única");
            } else if (pregunta instanceof PreguntaSeleccioMultiple) {
                System.out.println("4. Gestionar opcions de selecció múltiple");
                System.out.println("5. Actualitzar límits de selecció");
            }
            System.out.println("0. Tornar");
            int maxim = (pregunta instanceof PreguntaSeleccioMultiple) ? 5 : 4;
            int opcio = llegirEnterEnRang("Escull una opció", 0, maxim);
            switch (opcio) {
                case 1 -> pregunta.setEnunciat(llegirText("Nou enunciat"));
                case 2 -> pregunta.setObligatoria(llegirBoolea("Ha de ser obligatòria?"));
                case 3 -> pregunta.setPes(llegirPesVariable());
                case 4 -> {
                    if (pregunta instanceof PreguntaNum num) {
                        double min = llegirDouble("Nou mínim", num.getValorMin());
                        double max = llegirDouble("Nou màxim", num.getValorMax());
                        num.definirRang(min, max);
                    } else if (pregunta instanceof PreguntaText text) {
                        int limit = llegirEnterPositiu("Nou nombre màxim de caràcters");
                        text.setNumCaracters(limit);
                    } else if (pregunta instanceof PreguntaSeleccioUnica unica) {
                        gestionarOpcionsSeleccioUnica(unica);
                    } else if (pregunta instanceof PreguntaSeleccioMultiple multiple) {
                        gestionarOpcionsSeleccioMultiple(multiple);
                    }
                }
                case 5 -> {
                    if (pregunta instanceof PreguntaSeleccioMultiple multiple) {
                        int nouMin = llegirEnterEnRang("Nou mínim d'opcions", 0, multiple.getOpcions().size());
                        int nouMax = llegirEnterEnRang(
                                "Nou màxim d'opcions",
                                Math.max(1, nouMin),
                                multiple.getOpcions().size());
                        multiple.definirLimits(nouMin, nouMax);
                    }
                }
                case 0 -> sortir = true;
                default -> System.out.println("Opció no vàlida");
            }
        }
    }

    /**
     * Menú auxiliar per afegir, eliminar o ordenar opcions d'una pregunta d'opció única.
     */
    private void gestionarOpcionsSeleccioUnica(PreguntaSeleccioUnica pregunta) {
        boolean tornar = false;
        while (!tornar) {
            System.out.println("Opcions actuals: " + pregunta.getOpcions());
            System.out.println("1. Afegir opció");
            System.out.println("2. Eliminar opció");
            System.out.println("3. Reordenar opcions");
            System.out.println("4. Canviar mode ordenat");
            System.out.println("0. Tornar");
            int opcio = llegirEnterEnRang("Escull una opció", 0, 4);
            switch (opcio) {
                case 1 -> pregunta.afegirOpcio(llegirText("Nova opció"));
                case 2 -> pregunta.eliminarOpcio(llegirText("Opció a eliminar"));
                case 3 -> {
                    int origen = llegirEnterEnRang("Posició origen", 1, pregunta.getOpcions().size()) - 1;
                    int desti = llegirEnterEnRang("Posició destí", 1, pregunta.getOpcions().size()) - 1;
                    pregunta.moureOpcio(origen, desti);
                }
                case 4 -> pregunta.setOrdenada(llegirBoolea("Les opcions han d'estar ordenades?"));
                case 0 -> tornar = true;
                default -> System.out.println("Opció no vàlida");
            }
        }
    }

    /**
     * Gestor d'opcions per a preguntes de selecció múltiple.
     */
    private void gestionarOpcionsSeleccioMultiple(PreguntaSeleccioMultiple pregunta) {
        boolean tornar = false;
        while (!tornar) {
            System.out.println("Opcions actuals: " + pregunta.getOpcions());
            System.out.println("1. Afegir opció");
            System.out.println("2. Eliminar opció");
            System.out.println("3. Reordenar opcions");
            System.out.println("0. Tornar");
            int opcio = llegirEnterEnRang("Escull una opció", 0, 3);
            switch (opcio) {
                case 1 -> pregunta.afegirOpcio(llegirText("Nova opció"));
                case 2 -> pregunta.eliminarOpcio(llegirText("Opció a eliminar"));
                case 3 -> {
                    int origen = llegirEnterEnRang("Posició origen", 1, pregunta.getOpcions().size()) - 1;
                    int desti = llegirEnterEnRang("Posició destí", 1, pregunta.getOpcions().size()) - 1;
                    pregunta.moureOpcio(origen, desti);
                }
                case 0 -> tornar = true;
                default -> System.out.println("Opció no vàlida");
            }
        }
    }

    /**
     * Elimina una pregunta d'una enquesta després de confirmar.
     */
    private void eliminarPregunta(Enquesta enquesta) {
        Pregunta pregunta = seleccionarPregunta(enquesta);
        if (pregunta == null) {
            return;
        }
        boolean confirmat = llegirBoolea("Eliminar la pregunta " + pregunta.getId() + "?");
        if (confirmat) {
            enquesta.eliminarPregunta(pregunta.getId());
            System.out.println("Pregunta eliminada.");
        }
    }

    /**
     * Recol·loca una pregunta a una nova posició dins de l'enquesta.
     */
    private void reordenarPreguntes(Enquesta enquesta) {
        Pregunta pregunta = seleccionarPregunta(enquesta);
        if (pregunta == null) {
            return;
        }
        int novaPosicio = llegirEnterEnRang(
                "Nova posició",
                1,
                enquesta.getPreguntes().size()) - 1;
        enquesta.mourePregunta(pregunta.getId(), novaPosicio);
        System.out.println("Ordre actualitzat.");
    }

    /**
     * Actualitza el títol o descripció d'una enquesta mantenint els valors existents si cal.
     */
    private void editarMetadadesEnquesta(Enquesta enquesta) {
        String nouTitol = llegirText("Nou títol (enter per mantenir)");
        if (!nouTitol.isBlank()) {
            enquesta.setTitol(nouTitol);
        }
        String novaDescripcio = llegirText("Nova descripció (enter per mantenir)");
        if (!novaDescripcio.isBlank()) {
            enquesta.setDescripcio(novaDescripcio);
        }
    }

    /**
     * Construeix una pregunta del tipus indicat recollint tots els paràmetres necessaris.
     */
    private Pregunta construirPregunta(Enquesta enquesta, int tipus) {
        String id = "P_" + System.currentTimeMillis();
        String enunciat = llegirText("Enunciat");
        boolean obligatoria = llegirBoolea("És obligatòria (s/n)?");
        Pregunta pregunta;
        switch (tipus) {
            case 1 -> {
                int limit = llegirEnterPositiu("Nombre màxim de caràcters");
                pregunta = new PreguntaText(id, enunciat, obligatoria, limit);
            }
            case 2 -> {
                double min = llegirDouble("Valor mínim permès", 0d);
                double max = llegirDouble("Valor màxim permès", Double.MAX_VALUE);
                pregunta = new PreguntaNum(id, enunciat, obligatoria, min, max);
            }
            case 3 -> {
                List<String> opcions = llegirOpcions();
                boolean ordenada = llegirBoolea("Les opcions tenen ordre (s/n)?");
                pregunta = new PreguntaSeleccioUnica(id, enunciat, obligatoria, opcions, ordenada);
            }
            case 4 -> {
                List<String> opcions = llegirOpcions();
                int min = llegirEnterPositiu("Mínim d'opcions a marcar");
                int max = llegirEnterPositiu("Màxim d'opcions a marcar");
                pregunta = new PreguntaSeleccioMultiple(id, enunciat, obligatoria, opcions, min, max);
            }
            default -> throw new IllegalArgumentException("Tipus de pregunta desconegut");
        }
        double pes = llegirPesVariable();
        pregunta.setPes(pes);
        System.out.printf("Pregunta creada amb id %s.%n", id);
        return pregunta;
    }

    /**
     * Mostra totes les enquestes carregades amb el seu resum.
     */
    private void llistarEnquestes() {
        List<Enquesta> enquestes = ctrlEnquesta.llistarEnquestes();
        if (enquestes.isEmpty()) {
            System.out.println("No hi ha cap enquesta enregistrada.");
            return;
        }
        for (Enquesta enquesta : enquestes) {
            System.out.printf("- %s: %s (%d preguntes)\n",
                    enquesta.getId(),
                    enquesta.getTitol(),
                    enquesta.getPreguntes().size());
        }
    }

    /**
     * Demana una ruta CSV i importa tots els formularis.
     */
    private void importarEnquestes() {
        try {
            Path path = demanarFitxerRelatiu("Path del fitxer CSV d'enquestes a importar");
            ctrlDomini.importarEnquestesCsv(path);
            System.out.println("Enquestes importades correctament.");
        } catch (IOException e) {
            System.out.println("No s'ha pogut importar el fitxer: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error inesperat: " + e.getMessage());
        }
    }

    /**
     * Exporta totes les enquestes actives a un fitxer CSV.
     */
    private void exportarEnquestes() {
        try {
            Path path = demanarFitxerRelatiu("Nom del fitxer CSV on exportar les enquestes");
            List<String> ids = ctrlEnquesta.llistarEnquestes().stream().map(Enquesta::getId).toList();
            ctrlDomini.exportarEnquestesCsv(path, ids);
            System.out.println("Enquestes exportades correctament.");
        } catch (IOException e) {
            System.out.println("No s'ha pogut escriure el fitxer: " + e.getMessage());
        }
    }

    /**
     * Crea una resposta d'enquesta recollint les respostes de l'usuari.
     */
    private void crearResposta() {
        if (!assegurarEnquestesDisponibles()) {
            return;
        }
        try {
            Enquesta enquesta = seleccionarEnquesta("Selecciona l'enquesta per respondre");
            if (enquesta == null) {
                return;
            }
            String idResposta = "RESP_" + System.currentTimeMillis();
            RespostaEnquesta resposta = ctrlResposta.crearResposta(enquesta.getId(), idResposta);
            if (enquesta.getPreguntes().isEmpty()) {
                System.out.println("L'enquesta no té preguntes; s'ha creat la resposta buida.");
            } else {
                List<Pregunta> preguntes = enquesta.getPreguntes();
                for (int i = 0; i < preguntes.size(); i++) {
                    Pregunta pregunta = preguntes.get(i);
                    RespostaPregunta respostaPregunta = llegirRespostaPregunta(
                            pregunta,
                            i + 1,
                            preguntes.size());
                    if (respostaPregunta != null) {
                        resposta.afegirResposta(respostaPregunta);
                    }
                }
                resposta.validarRespostaEnquesta();
            }
            System.out.printf("Resposta %s creada correctament.%n", resposta.getId());
        } catch (Exception e) {
            System.out.println("Error en crear la resposta: " + e.getMessage());
        }
    }

    /**
     * Llegeix i valida una resposta concreta segons el tipus de pregunta.
     */
    private RespostaPregunta llegirRespostaPregunta(Pregunta pregunta, int ordre, int total) {
        while (true) {
            System.out.println();
            System.out.printf("Pregunta %d/%d%n", ordre, total);
            System.out.printf("[%s] %s%s%n",
                    pregunta.getClass().getSimpleName(),
                    pregunta.getEnunciat(),
                    pregunta.isObligatoria() ? " (obligatòria)" : "");
            mostrarAjudaPregunta(pregunta);
            System.out.print("Resposta: ");
            String entrada = scanner.nextLine().trim();
            if (entrada.isEmpty() && !pregunta.isObligatoria()) {
                return null;
            }
            try {
                if (pregunta instanceof PreguntaText) {
                    return new RespostaText(pregunta.getId(), entrada);
                } else if (pregunta instanceof PreguntaNum) {
                    Double valor = entrada.isEmpty() ? null : Double.parseDouble(entrada);
                    return new RespostaNum(pregunta.getId(), valor);
                } else if (pregunta instanceof PreguntaSeleccioUnica unica) {
                    String valor = convertirEntradaOpcio(entrada, unica.getOpcions());
                    return new RespostaSeleccioUnica(pregunta.getId(), valor);
                } else if (pregunta instanceof PreguntaSeleccioMultiple multiple) {
                    Set<String> opcions = new LinkedHashSet<>();
                    for (String element : entrada.split(",")) {
                        String net = element.trim();
                        if (!net.isEmpty()) {
                            opcions.add(convertirEntradaOpcio(net, multiple.getOpcions()));
                        }
                    }
                    return new RespostaSeleccioMultiple(pregunta.getId(), opcions);
                } else {
                    throw new IllegalStateException("Tipus de pregunta no suportat");
                }
            } catch (NumberFormatException ex) {
                System.out.println("Cal introduir un nombre vàlid.");
            } catch (Exception ex) {
                System.out.println("Resposta no vàlida: " + ex.getMessage());
            }
        }
    }

    /**
     * Llista totes les respostes disponibles per a l'enquesta seleccionada.
     */
    private void llistarRespostes() {
        if (!assegurarEnquestesDisponibles()) {
            return;
        }
        try {
            Enquesta enquesta = seleccionarEnquesta("Selecciona l'enquesta a consultar");
            if (enquesta == null) {
                return;
            }
            List<RespostaEnquesta> respostes = ctrlResposta.llistarRespostes(enquesta.getId());
            if (respostes.isEmpty()) {
                System.out.println("No hi ha respostes enregistrades per a aquesta enquesta.");
                return;
            }
            int idx = 1;
            for (RespostaEnquesta resposta : respostes) {
                System.out.printf("Resposta %d:%n", idx++);
                for (Map.Entry<String, RespostaPregunta> entry : resposta.getRespostes().entrySet()) {
                    System.out.printf("  %s -> %s%n", entry.getKey(), resumResposta(entry.getValue()));
                }
            }
        } catch (Exception e) {
            System.out.println("No s'han pogut llistar les respostes: " + e.getMessage());
        }
    }

    /**
     * Genera una representació curta i llegible d'una resposta.
     */
    private String resumResposta(RespostaPregunta resposta) {
        if (resposta instanceof RespostaText text) {
            return text.getValorResposta();
        } else if (resposta instanceof RespostaNum num) {
            return num.getValorResposta() == null ? "(sense valor)" : num.getValorResposta().toString();
        } else if (resposta instanceof RespostaSeleccioUnica unica) {
            return unica.getOpcioMarcada() == null ? "(sense selecció)" : unica.getOpcioMarcada();
        } else if (resposta instanceof RespostaSeleccioMultiple multiple) {
            return multiple.getOpcionsMarcades().toString();
        }
        return "";
    }

    /**
     * Importa respostes des d'un CSV fent servir el controlador corresponent.
     */
    private void importarRespostes() {
        try {
            Path path = demanarFitxerRelatiu("Nom del fitxer CSV de respostes a importar");
            ctrlDomini.importarRespostesCsv(path);
            System.out.println("Respostes importades correctament.");
        } catch (IOException e) {
            System.out.println("Error d'entrada/sortida: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("No s'han pogut importar les respostes: " + e.getMessage());
        }
    }

    /**
     * Exporta totes les respostes a un fitxer CSV.
     */
    private void exportarRespostes() {
        try {
            Enquesta enquesta = seleccionarEnquesta("Selecciona l'enquesta per exportar les respostes");
            if (enquesta == null) return;
            Path path = demanarFitxerRelatiu("Nom del fitxer CSV per exportar les respostes");
            Map<String, RespostaEnquesta> respostesMap = ctrlResposta.obtenirRespostesMap(enquesta.getId());
            List<String> ids = new ArrayList<>(respostesMap.keySet());
            ctrlDomini.exportarRespostesCsv(path, enquesta.getId(), ids);
            System.out.println("Respostes exportades correctament.");
        } catch (IOException e) {
            System.out.println("No s'ha pogut escriure el fitxer: " + e.getMessage());
        }
    }

    /**
     * Configura i executa un clustering K-means sobre una enquesta.
     */
    private void executarKmeans() {
        if (!assegurarEnquestesDisponibles()) {
            return;
        }
        try {
            Enquesta enquesta = seleccionarEnquesta("Selecciona l'enquesta per analitzar");
            if (enquesta == null) {
                return;
            }
            int k = llegirEnterPositiu("Nombre de clusters");
            int iteracions = llegirEnterPositiu("Nombre màxim d'iteracions");
            double tolerancia = llegirDouble("Tolerància", 0.001d);
            boolean plusPlus = llegirBoolea("Inicialització K-means++ (s/n)?");
            Clustering clustering = ctrlAnalisi.executarKmeans(enquesta.getId(), k, iteracions, tolerancia, plusPlus);
            darrerClustering = clustering;
            enquestaClustering = enquesta.getId();
            darreraAvaluacio = ctrlAnalisi.avaluar(clustering);
            mostrarResultatClustering(clustering, darreraAvaluacio);
        } catch (Exception e) {
            System.out.println("No s'ha pogut executar el clustering: " + e.getMessage());
        }
    }

    /**
     * Mostra un resum dels clusters generats i les seves mètriques.
     */
    private void mostrarResultatClustering(Clustering clustering, Avaluacio avaluacio) {
        Map<Integer, List<RespostaEnquesta>> clusters = clustering.getClusters();
        List<Centroide> centroides = clustering.getCentroides();
        System.out.printf("Clusters generats: %d%n", clusters.size());
        for (Map.Entry<Integer, List<RespostaEnquesta>> entry : clusters.entrySet()) {
            int clusterId = entry.getKey();
            List<RespostaEnquesta> membres = entry.getValue();
            System.out.printf("  Cluster %d -> %d respostes%n", clusterId, membres.size());
            Centroide centroide = (clusterId >= 0 && clusterId < centroides.size()) ? centroides.get(clusterId) : null;
            for (RespostaEnquesta resposta : membres) {
                double distancia = centroide == null ? 0d : centroide.distancia(resposta);
                System.out.printf("    - %s (dist=%.4f)%n", resposta.getId(), distancia);
            }
        }
        if (avaluacio != null) {
            System.out.printf("Silhueta mitjana: %.5f%n", avaluacio.getSilhueta());
            System.out.printf("SSE total: %.5f%n", avaluacio.getSse());
            System.out.printf("Calinski-Harabasz: %.5f%n", avaluacio.getCalinskiHarabasz());
            System.out.printf("Davies-Bouldin: %.5f%n", avaluacio.getDaviesBouldin());
            List<Double> sseClusters = avaluacio.getSsePerCluster();
            if (!sseClusters.isEmpty()) {
                System.out.println("SSE per clúster (per analitzar elbow):");
                for (int i = 0; i < sseClusters.size(); i++) {
                    System.out.printf("  Cluster %d -> %.5f%n", i, sseClusters.get(i));
                }
            }
        }
    }

    /**
     * Torna a mostrar l'últim resultat de clustering guardat en memòria.
     */
    private void mostrarDarrerResultat() {
        if (darrerClustering == null) {
            System.out.println("Encara no s'ha executat cap clustering.");
            return;
        }
        System.out.printf("Darrera anàlisi per a l'enquesta %s%n", enquestaClustering);
        mostrarResultatClustering(darrerClustering, darreraAvaluacio);
    }

    /**
     * Escriu en CSV l'assignació de respostes del darrer clustering.
     */
    private void exportarDarrerClustering() {
        if (darrerClustering == null || enquestaClustering == null) {
            System.out.println("Cal executar primer un clustering.");
            return;
        }
        try {
            Path path = demanarFitxerRelatiu("Nom del fitxer CSV per exportar l'assignació del clustering");
            List<List<String>> dades = ctrlAnalisi.exportarClusters(enquestaClustering, darrerClustering);
            CsvUtils.escriure(path, dades);
            System.out.println("Assignacions exportades correctament.");
        } catch (IOException e) {
            System.out.println("No s'ha pogut escriure el fitxer: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Error en exportar: " + e.getMessage());
        }
    }

    /**
     * Executa el mètode del colze per suggerir el millor valor de k automàticament.
     */
    private void seleccionarKAutomaticament() {
        if (!assegurarEnquestesDisponibles()) {
            return;
        }
        try {
            Enquesta enquesta = seleccionarEnquesta("Selecciona l'enquesta per analitzar");
            if (enquesta == null) {
                return;
            }
            int minK = llegirEnterPositiu("Nombre mínim de clústers a provar");
            int maxK = llegirEnterPositiu("Nombre màxim de clústers a provar");
            if (maxK < minK) {
                System.out.println("El màxim ha de ser igual o superior al mínim.");
                return;
            }
            int iteracions = llegirEnterPositiu("Nombre màxim d'iteracions");
            double tolerancia = llegirDouble("Tolerància", 0.001d);
            boolean plusPlus = llegirBoolea("Inicialització K-means++ (s/n)?");
                SeleccioK resultat = ctrlAnalisi.seleccionarKElbow(
                    enquesta.getId(),
                    minK,
                    maxK,
                    iteracions,
                    tolerancia,
                    plusPlus);
            darrerClustering = resultat.getClusteringSeleccionat();
            darreraAvaluacio = resultat.getAvaluacioSeleccionada();
            enquestaClustering = enquesta.getId();
            mostrarResultatSeleccioAutomatica(resultat);
        } catch (Exception e) {
            System.out.println("No s'ha pogut calcular la selecció automàtica de k: " + e.getMessage());
        }
    }

    /**
     * Mostra per pantalla les dades generades durant el mètode del colze.
     */
    private void mostrarResultatSeleccioAutomatica(SeleccioK resultat) {
        System.out.println("Resultats del mètode del colze:");
        List<Integer> valorsK = resultat.getValorsK();
        List<Double> valorsSse = resultat.getValorsSse();
        List<Double> valorsVarianca = resultat.getValorsVarianca();
        for (int i = 0; i < valorsK.size(); i++) {
            System.out.printf("  k=%d -> SSE=%.5f | Variança explicada=%.2f%%%n",
                    valorsK.get(i),
                    valorsSse.get(i),
                    valorsVarianca.get(i) * 100d);
        }
        System.out.printf("K recomanat: %d%n", resultat.getMillorK());
        mostrarResultatClustering(resultat.getClusteringSeleccionat(), resultat.getAvaluacioSeleccionada());
    }

    /**
     * Demana un nom d'arxiu i construeix el path corresponent dins del directori actual.
     */
    private Path demanarFitxerRelatiu(String missatge) {
        while (true) {
            String nomFitxer = llegirText(missatge + " (nom d'arxiu)");
            if (nomFitxer.isBlank()) {
                System.out.println("Cal indicar un nom de fitxer.");
                continue;
            }
            Path base = Path.of(System.getProperty("user.dir"));
            Path resultat = base.resolve(nomFitxer).normalize();
            System.out.println("S'utilitzarà el fitxer: " + resultat);
            return resultat;
        }
    }

    /**
     * Llegeix una línia de text mostrant un missatge prefixat.
     */
    private String llegirText(String missatge) {
        System.out.print(missatge + ": ");
        return scanner.nextLine().trim();
    }

    /**
     * Garanteix que hi hagi almenys una enquesta carregada, oferint importar-ne una.
     */
    private boolean assegurarEnquestesDisponibles() {
        if (!ctrlEnquesta.llistarEnquestes().isEmpty()) {
            return true;
        }
        System.out.println("No hi ha cap enquesta carregada.");
        if (llegirBoolea("Vols importar una enquesta ara")) {
            importarEnquestes();
            if (!ctrlEnquesta.llistarEnquestes().isEmpty()) {
                return true;
            }
        }
        System.out.println("Operació cancel·lada: encara no hi ha enquestes disponibles.");
        return false;
    }

    /**
     * Mostra informació contextual sobre com respondre una pregunta segons el seu tipus.
     */
    private void mostrarAjudaPregunta(Pregunta pregunta) {
        if (pregunta instanceof PreguntaText text) {
            System.out.printf("(resposta oberta, màxim %d caràcters)%n", text.getNumCaracters());
        } else if (pregunta instanceof PreguntaNum num) {
            System.out.printf("(introdueix un valor entre %.2f i %.2f)%n",
                    num.getValorMin(),
                    num.getValorMax());
        } else if (pregunta instanceof PreguntaSeleccioUnica unica) {
            System.out.println("(triar una única opció; pots escriure el text o el número)");
            mostrarOpcions(unica.getOpcions());
        } else if (pregunta instanceof PreguntaSeleccioMultiple multiple) {
            System.out.printf("(triar entre %d i %d opcions; separa-les amb comes)%n",
                    multiple.getMinOpcions(),
                    multiple.getMaxOpcions());
            mostrarOpcions(multiple.getOpcions());
        }
    }

    /**
     * Imprimeix una llista numerada d'opcions.
     */
    private void mostrarOpcions(List<String> opcions) {
        for (int i = 0; i < opcions.size(); i++) {
            System.out.printf("  %d) %s%n", i + 1, opcions.get(i));
        }
    }

    /**
     * Traduïx una entrada (text o índex) a l'opció textual corresponent.
     */
    private String convertirEntradaOpcio(String entrada, List<String> opcionsDisponibles) {
        if (entrada.matches("\\d+")) {
            int index = Integer.parseInt(entrada);
            if (index < 1 || index > opcionsDisponibles.size()) {
                throw new IllegalArgumentException("L'índex indicat no existeix");
            }
            return opcionsDisponibles.get(index - 1);
        }
        return entrada;
    }

    /**
     * Demana una resposta binària (sí/no) repetint fins obtenir una entrada vàlida.
     */
    private boolean llegirBoolea(String missatge) {
        while (true) {
            String entrada = llegirText(missatge + " (s/n)").toLowerCase(Locale.ROOT);
            if (entrada.equals("s") || entrada.equals("si")) {
                return true;
            } else if (entrada.equals("n") || entrada.equals("no")) {
                return false;
            }
            System.out.println("Introdueix 's' o 'n'.");
        }
    }

    /**
     * Llegeix un enter > 0 gestionant errors d'entrada.
     */
    private int llegirEnterPositiu(String missatge) {
        while (true) {
            try {
                int valor = Integer.parseInt(llegirText(missatge));
                if (valor > 0) {
                    return valor;
                }
                System.out.println("Cal un enter positiu.");
            } catch (NumberFormatException e) {
                System.out.println("Introdueix un número vàlid.");
            }
        }
    }

    /**
     * Llegeix un enter en un rang determinat, repetint fins que sigui vàlid.
     */
    private int llegirEnterEnRang(String missatge, int min, int max) {
        while (true) {
            try {
                int valor = Integer.parseInt(llegirText(missatge + " [" + min + "-" + max + "]"));
                if (valor >= min && valor <= max) {
                    return valor;
                }
                System.out.println("Valor fora de rang.");
            } catch (NumberFormatException e) {
                System.out.println("Introdueix un número vàlid.");
            }
        }
    }

    /**
     * Llegeix un valor decimal permetent mantenir un valor per defecte.
     */
    private double llegirDouble(String missatge, double perDefecte) {
        while (true) {
            String textDefecte = (perDefecte == Double.MAX_VALUE) ? "infinit" : String.valueOf(perDefecte);
            String entrada = llegirText(missatge + " (enter per defecte=" + textDefecte + ")");
            if (entrada.isBlank()) {
                return perDefecte;
            }
            try {
                return Double.parseDouble(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Introdueix un nombre vàlid.");
            }
        }
    }

    /**
     * Llegeix un pes entre 0 i 1 reutilitzant la validació de llegirDouble.
     */
    private double llegirPesVariable() {
        while (true) {
            double pes = llegirDouble("Pes de la variable [0-1]", 1d);
            if (pes >= 0d && pes <= 1d) {
                return pes;
            }
            System.out.println("El pes ha d'estar en l'interval [0,1].");
        }
    }

    /**
     * Recull un conjunt d'opcions (una per línia) fins a trobar una línia buida.
     */
    private List<String> llegirOpcions() {
        List<String> opcions = new ArrayList<>();
        System.out.println("Introdueix una opció per línia (en blanc per acabar):");
        while (true) {
            String entrada = scanner.nextLine().trim();
            if (entrada.isEmpty()) {
                break;
            }
            opcions.add(entrada);
        }
        if (opcions.isEmpty()) {
            throw new IllegalArgumentException("Cal introduir com a mínim una opció");
        }
        return opcions;
    }
}
