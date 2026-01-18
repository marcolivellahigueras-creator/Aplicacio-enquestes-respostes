package Presentacio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Diàleg per mostrar els detalls complets d'una enquesta.
 * 
 * DESACOBLAT: Rep EnquestesActions per injecció, no depèn de CtrlPresentacio.
 */
public class DialogDetallsEnquesta extends DialogBase {
    private final EnquestesActions actions;
    private final String idEnquesta;
    private final Map<String, String> dadesEnquesta;

    /**
     * Construeix el diàleg de detalls d'enquesta.
     * @param parent finestra pare
     * @param idEnquesta ID de l'enquesta
     * @param actions interfície d'accions d'enquestes
     */
    public DialogDetallsEnquesta(JFrame parent, String idEnquesta, EnquestesActions actions) {
        super(parent, "Detalls de l'Enquesta", true, true); // Mode visualització
        this.actions = actions;
        this.idEnquesta = idEnquesta;
        this.dadesEnquesta = actions.obtenirDadesEnquesta(idEnquesta);
        inicialitzar();
    }

    @Override
    protected String getTitolDialog() {
        return dadesEnquesta != null ? dadesEnquesta.get("titol") : "Enquesta";
    }

    @Override
    protected JComponent crearCapcalera() {
        if (dadesEnquesta == null) {
            return crearCapcaleraDecorada("Enquesta no trobada", "", new Color(52, 73, 94));
        }
        return crearCapcaleraDecorada(
            dadesEnquesta.get("titol"),
            "ID: " + idEnquesta + " | 📋 " + dadesEnquesta.get("numPreguntes") + " preguntes",
            new Color(52, 73, 94)
        );
    }

    @Override
    protected JComponent crearContingut() {
        return crearTaulaPreguntes();
    }

    @Override
    protected Dimension getMidaMinima() {
        return new Dimension(600, 500);
    }

    /**
     * Crea la taula amb les preguntes de l'enquesta.
     */
    private JScrollPane crearTaulaPreguntes() {
        String[] columnes = {"#", "Tipus", "Enunciat", "Obligatòria", "Pes", "Detalls"};
        DefaultTableModel model = new DefaultTableModel(columnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        List<Map<String, String>> preguntes = actions.llistarPreguntes(idEnquesta);
        for (int i = 0; i < preguntes.size(); i++) {
            Map<String, String> p = preguntes.get(i);
            String tipus = obtenirTipusPregunta(p.get("tipus"));
            String detalls = obtenirDetallsPregunta(p);
            Object[] fila = {
                i + 1,
                tipus,
                p.get("enunciat"),
                "true".equals(p.get("obligatoria")) ? "✓" : "",
                String.format("%.2f", Double.parseDouble(p.get("pes"))),
                detalls
            };
            model.addRow(fila);
        }

        JTable taula = new JTable(model);
        taula.setFont(ComponentsVisuals.FONT_NORMAL);
        taula.setRowHeight(30);
        taula.getTableHeader().setFont(ComponentsVisuals.FONT_SUBTITOL);
        taula.getTableHeader().setBackground(new Color(52, 73, 94));
        taula.getTableHeader().setForeground(Color.WHITE);

        // Configurar amplades
        taula.getColumnModel().getColumn(0).setPreferredWidth(30);
        taula.getColumnModel().getColumn(1).setPreferredWidth(100);
        taula.getColumnModel().getColumn(2).setPreferredWidth(200);
        taula.getColumnModel().getColumn(3).setPreferredWidth(70);
        taula.getColumnModel().getColumn(4).setPreferredWidth(50);
        taula.getColumnModel().getColumn(5).setPreferredWidth(150);

        return new JScrollPane(taula);
    }

    /**
     * Obté el tipus de pregunta com a text visual.
     */
    private String obtenirTipusPregunta(String tipus) {
        return switch (tipus) {
            case "numerica" -> "📊 Numèrica";
            case "seleccio_unica" -> "🔘 Selecció Única";
            case "seleccio_multiple" -> "☑️ Selecció Múltiple";
            case "text" -> "📝 Text";
            default -> "❓ Desconegut";
        };
    }

    /**
     * Obté els detalls específics de la pregunta.
     */
    private String obtenirDetallsPregunta(Map<String, String> p) {
        String tipus = p.get("tipus");
        return switch (tipus) {
            case "numerica" -> "Rang: [" + p.get("min") + " - " + p.get("max") + "]";
            case "seleccio_unica", "seleccio_multiple" -> {
                String opcions = p.get("opcions");
                int numOpcions = opcions != null && !opcions.isEmpty() ? opcions.split("\\|").length : 0;
                yield numOpcions + " opcions";
            }
            case "text" -> "Text lliure";
            default -> "";
        };
    }
}
