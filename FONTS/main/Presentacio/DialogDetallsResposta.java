package Presentacio;

import javax.swing.*;
import java.awt.*;
import java.util.Map;
import java.util.List;

/**
 * Diàleg per mostrar els detalls complets d'una resposta.
 * Utilitza DialogBase en mode visualització (només botó Tancar).
 * 
 * DESACOBLAT: Rep RespostesActions per injecció, no depèn de CtrlPresentacio.
 */
public class DialogDetallsResposta extends DialogBase {
    private final RespostesActions actions;
    private final String idEnquesta;
    private final String idResposta;
    private Map<String, String> dadesEnquesta;
    private List<Map<String, String>> preguntes;
    private Map<String, String> dadesResposta;

    /**
     * Construeix el diàleg de detalls de resposta.
     * @param parent finestra pare
     * @param idEnquesta ID de l'enquesta
     * @param idResposta ID de la resposta
     * @param actions interfície d'accions de respostes
     */
    public DialogDetallsResposta(JFrame parent, String idEnquesta, String idResposta, RespostesActions actions) {
        super(parent, "Detalls de la Resposta", true, true); // Mode visualització
        this.actions = actions;
        this.idEnquesta = idEnquesta;
        this.idResposta = idResposta;
        this.dadesEnquesta = actions.obtenirDadesEnquesta(idEnquesta);
        this.preguntes = actions.llistarPreguntes(idEnquesta);
        this.dadesResposta = actions.obtenirDadesResposta(idEnquesta, idResposta);
        inicialitzar();
    }

    @Override
    protected String getTitolDialog() {
        return "Resposta: " + idResposta;
    }

    @Override
    protected JComponent crearCapcalera() {
        int numRespostes = contarRespostes();
        int numPreguntes = preguntes.size();
        String titol = dadesEnquesta != null ? dadesEnquesta.get("titol") : "";
        return crearCapcaleraDecorada(
            "📝 Resposta: " + idResposta,
            "Enquesta: " + titol + " | Respostes: " + numRespostes + "/" + numPreguntes,
            new Color(155, 89, 182)
        );
    }

    /**
     * Compta quantes preguntes tenen resposta.
     */
    private int contarRespostes() {
        if (dadesResposta == null) return 0;
        int count = 0;
        for (Map<String, String> pregunta : preguntes) {
            String idPregunta = pregunta.get("id");
            String valor = dadesResposta.get(idPregunta);
            if (valor != null && !valor.isEmpty()) {
                count++;
            }
        }
        return count;
    }

    @Override
    protected JComponent crearContingut() {
        return crearPanelRespostes();
    }

    @Override
    protected Dimension getMidaMinima() {
        return new Dimension(600, 450);
    }

    /**
     * Crea el panell amb les respostes.
     */
    private JScrollPane crearPanelRespostes() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);

        for (int i = 0; i < preguntes.size(); i++) {
            Map<String, String> pregunta = preguntes.get(i);
            String idPregunta = pregunta.get("id");
            String valorResposta = dadesResposta != null ? dadesResposta.get(idPregunta) : null;
            
            JPanel panelPregunta = crearPanelPreguntaResposta(i + 1, pregunta, valorResposta);
            panel.add(panelPregunta);
            panel.add(Box.createVerticalStrut(10));
        }

        JScrollPane scroll = new JScrollPane(panel);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    /**
     * Crea un panell individual per una pregunta i la seva resposta.
     */
    private JPanel crearPanelPreguntaResposta(int numero, Map<String, String> pregunta, String valorResposta) {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        boolean obligatoria = "true".equals(pregunta.get("obligatoria"));
        boolean teResposta = valorResposta != null && !valorResposta.isEmpty();

        // Determinar color segons si està resposta
        if (teResposta) {
            panel.setBackground(new Color(232, 245, 233));
        } else if (obligatoria) {
            panel.setBackground(new Color(255, 235, 238));
        } else {
            panel.setBackground(new Color(248, 249, 250));
        }

        // Enunciat
        String tipus = obtenirTipusLlegible(pregunta.get("tipus"));
        JLabel lblEnunciat = new JLabel("<html><b>" + numero + ". " + pregunta.get("enunciat") + "</b> <i>(" + tipus + ")</i></html>");
        lblEnunciat.setFont(ComponentsVisuals.FONT_NORMAL);
        panel.add(lblEnunciat, BorderLayout.NORTH);

        // Resposta
        String respostaFormatada = formatarResposta(pregunta.get("tipus"), valorResposta);
        JLabel lblResposta = new JLabel("<html><b>Resposta:</b> " + respostaFormatada + "</html>");
        lblResposta.setFont(ComponentsVisuals.FONT_NORMAL);
        lblResposta.setBorder(BorderFactory.createEmptyBorder(5, 10, 0, 0));
        panel.add(lblResposta, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Converteix el tipus a text llegible.
     */
    private String obtenirTipusLlegible(String tipus) {
        if (tipus == null) return "Desconegut";
        switch (tipus) {
            case "numerica": return "Numèrica";
            case "seleccio_unica": return "Selecció Única";
            case "seleccio_multiple": return "Selecció Múltiple";
            case "text": return "Text";
            default: return "Desconegut";
        }
    }

    /**
     * Formata la resposta per mostrar-la.
     */
    private String formatarResposta(String tipus, String valor) {
        if (valor == null || valor.isEmpty()) {
            return "<i style='color:gray'>Sense resposta</i>";
        }

        if ("seleccio_multiple".equals(tipus)) {
            // Les opcions múltiples estan separades per |
            return valor.replace("|", ", ");
        }

        return valor;
    }
}
