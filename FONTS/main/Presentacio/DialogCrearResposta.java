package Presentacio;

import javax.swing.*;
import java.awt.*;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.Set;
import java.util.HashSet;

/**
 * Diàleg per crear una nova resposta a una enquesta.
 * 
 * DESACOBLAT: Rep RespostesActions per injecció, no depèn de CtrlPresentacio.
 */
public class DialogCrearResposta extends DialogBase {
    private final RespostesActions actions;
    private final String idEnquesta;
    private final String titolEnquesta;
    private List<Map<String, String>> preguntes;
    private JPanel panelPreguntes;
    protected Map<String, JComponent> campsResposta;

    /**
     * Construeix el diàleg per crear una nova resposta.
     * @param parent finestra pare
     * @param idEnquesta ID de l'enquesta
     * @param actions interfície d'accions de respostes
     */
    public DialogCrearResposta(JFrame parent, String idEnquesta, RespostesActions actions) {
        super(parent, "Nova Resposta", true, false);
        this.actions = actions;
        this.idEnquesta = idEnquesta;
        Map<String, String> dadesEnquesta = actions.obtenirDadesEnquesta(idEnquesta);
        this.titolEnquesta = dadesEnquesta != null ? dadesEnquesta.get("titol") : "";
        this.preguntes = actions.llistarPreguntes(idEnquesta);
        this.campsResposta = new HashMap<>();
        inicialitzar();
    }

    @Override
    protected String getTitolDialog() {
        return "Respondre enquesta";
    }

    @Override
    protected JComponent crearCapcalera() {
        return crearCapcaleraDecorada(
            "📝 Respondre enquesta",
            titolEnquesta + " | Les preguntes * són obligatòries",
            new Color(41, 128, 185)
        );
    }

    @Override
    protected JComponent crearContingut() {
        panelPreguntes = new JPanel();
        panelPreguntes.setLayout(new BoxLayout(panelPreguntes, BoxLayout.Y_AXIS));
        panelPreguntes.setBackground(Color.WHITE);

        crearCampsPreguntes();

        JScrollPane scrollPane = new JScrollPane(panelPreguntes);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        return scrollPane;
    }

    @Override
    protected boolean processar() {
        if (!validarRespostes()) {
            return false;
        }
        return desarResposta();
    }

    @Override
    protected String getTextBotoAcceptar() {
        return "Desar Resposta";
    }

    @Override
    protected Dimension getMidaMinima() {
        return new Dimension(600, 500);
    }

    /**
     * Crea els camps de resposta per a cada pregunta.
     */
    private void crearCampsPreguntes() {
        for (int i = 0; i < preguntes.size(); i++) {
            Map<String, String> p = preguntes.get(i);
            JPanel panelPregunta = crearPanelPregunta(i + 1, p);
            panelPreguntes.add(panelPregunta);
            panelPreguntes.add(Box.createVerticalStrut(10));
        }
    }

    /**
     * Crea un panell individual per una pregunta.
     */
    protected JPanel crearPanelPregunta(int numero, Map<String, String> pregunta) {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setBackground(new Color(248, 249, 250));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199)),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        // Capçalera amb enunciat i botó netejar
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        boolean obligatoria = "true".equals(pregunta.get("obligatoria"));
        String marca = obligatoria ? " *" : "";
        JLabel lblEnunciat = new JLabel("<html><b>" + numero + ". " + pregunta.get("enunciat") + marca + "</b></html>");
        lblEnunciat.setFont(ComponentsVisuals.FONT_SUBTITOL);
        headerPanel.add(lblEnunciat, BorderLayout.CENTER);

        JButton btnNetejar = crearBotoPetit("🧹 Netejar", ComponentsVisuals.COLOR_SECUNDARI);
        headerPanel.add(btnNetejar, BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);

        // Camp de resposta segons tipus
        JComponent campResposta = crearCampResposta(pregunta);
        panel.add(campResposta, BorderLayout.CENTER);

        campsResposta.put(pregunta.get("id"), campResposta);

        // Acció del botó netejar
        String tipus = pregunta.get("tipus");
        btnNetejar.addActionListener(e -> netejarCampResposta(tipus, campResposta));

        return panel;
    }

    /**
     * Neteja el camp de resposta segons el tipus de pregunta.
     */
    protected void netejarCampResposta(String tipus, JComponent camp) {
        if ("numerica".equals(tipus)) {
            JPanel panel = (JPanel) camp;
            for (Component c : panel.getComponents()) {
                if (c instanceof JTextField textField) {
                    textField.setText("");
                }
            }
        } else if ("seleccio_unica".equals(tipus)) {
            JPanel panel = (JPanel) camp;
            ButtonGroup grup = (ButtonGroup) panel.getClientProperty("buttonGroup");
            if (grup != null) {
                grup.clearSelection();
            }
        } else if ("seleccio_multiple".equals(tipus)) {
            JPanel panel = (JPanel) camp;
            for (Component c : panel.getComponents()) {
                if (c instanceof JCheckBox check) {
                    check.setSelected(false);
                }
            }
        } else if ("text".equals(tipus)) {
            JScrollPane scroll = (JScrollPane) camp;
            JTextArea area = (JTextArea) scroll.getViewport().getView();
            area.setText("");
        }
    }

    /**
     * Crea el camp de resposta segons el tipus de pregunta.
     */
    protected JComponent crearCampResposta(Map<String, String> pregunta) {
        String tipus = pregunta.get("tipus");
        
        if ("numerica".equals(tipus)) {
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            panel.setOpaque(false);
            
            JTextField campNumeric = new JTextField(10);
            campNumeric.setFont(ComponentsVisuals.FONT_SUBTITOL);
            campNumeric.setPreferredSize(new Dimension(150, 30));
            campNumeric.setToolTipText("Deixa buit si no vols respondre");
            
            String min = pregunta.get("min");
            String max = pregunta.get("max");
            panel.add(new JLabel("Valor (" + min + " - " + max + "): "));
            panel.add(campNumeric);
            return panel;
        }

        if ("seleccio_unica".equals(tipus)) {
            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            panel.setOpaque(false);
            ButtonGroup grup = new ButtonGroup();
            String opcionsStr = pregunta.get("opcions");
            if (opcionsStr != null && !opcionsStr.isEmpty()) {
                for (String opcio : opcionsStr.split("\\|")) {
                    JRadioButton radio = new JRadioButton(opcio);
                    radio.setFont(ComponentsVisuals.FONT_NORMAL);
                    radio.setOpaque(false);
                    radio.setActionCommand(opcio);
                    grup.add(radio);
                    panel.add(radio);
                }
            }
            panel.putClientProperty("buttonGroup", grup);
            return panel;
        }

        if ("seleccio_multiple".equals(tipus)) {
            JPanel panel = new JPanel();
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            panel.setOpaque(false);
            String opcionsStr = pregunta.get("opcions");
            if (opcionsStr != null && !opcionsStr.isEmpty()) {
                for (String opcio : opcionsStr.split("\\|")) {
                    JCheckBox check = new JCheckBox(opcio);
                    check.setFont(ComponentsVisuals.FONT_NORMAL);
                    check.setOpaque(false);
                    panel.add(check);
                }
            }
            return panel;
        }

        if ("text".equals(tipus)) {
            JTextArea area = new JTextArea(3, 40);
            area.setFont(ComponentsVisuals.FONT_NORMAL);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            return new JScrollPane(area);
        }

        return new JLabel("Tipus de pregunta no suportat");
    }

    /**
     * Valida les respostes.
     * @return true si les respostes són vàlides
     */
    protected boolean validarRespostes() {
        // Primer: validar camps numèrics amb valors invàlids
        for (Map<String, String> pregunta : preguntes) {
            if ("numerica".equals(pregunta.get("tipus"))) {
                JComponent camp = campsResposta.get(pregunta.get("id"));
                String error = validarCampNumeric(pregunta, camp);
                if (error != null) {
                    mostrarAvis(error);
                    return false;
                }
            }
        }

        // Verificar preguntes obligatòries
        for (Map<String, String> pregunta : preguntes) {
            JComponent camp = campsResposta.get(pregunta.get("id"));
            boolean teResposta = teRespostaCamp(pregunta, camp);

            if (!teResposta && "true".equals(pregunta.get("obligatoria"))) {
                mostrarAvis("La pregunta \"" + pregunta.get("enunciat") + "\" és obligatòria.");
                return false;
            }
        }

        // Verificar que hi ha almenys una resposta
        boolean teRespostes = false;
        for (Map<String, String> pregunta : preguntes) {
            JComponent camp = campsResposta.get(pregunta.get("id"));
            if (teRespostaCamp(pregunta, camp)) {
                teRespostes = true;
                break;
            }
        }

        if (!teRespostes) {
            mostrarAvis("Cal respondre almenys una pregunta.");
            return false;
        }

        return true;
    }

    /**
     * Comprova si un camp té resposta.
     */
    private boolean teRespostaCamp(Map<String, String> pregunta, JComponent camp) {
        String tipus = pregunta.get("tipus");
        
        if ("numerica".equals(tipus)) {
            JPanel panel = (JPanel) camp;
            for (Component c : panel.getComponents()) {
                if (c instanceof JTextField textField) {
                    return !textField.getText().trim().isEmpty();
                }
            }
        } else if ("seleccio_unica".equals(tipus)) {
            JPanel panel = (JPanel) camp;
            ButtonGroup grup = (ButtonGroup) panel.getClientProperty("buttonGroup");
            return grup != null && grup.getSelection() != null;
        } else if ("seleccio_multiple".equals(tipus)) {
            JPanel panel = (JPanel) camp;
            for (Component c : panel.getComponents()) {
                if (c instanceof JCheckBox check && check.isSelected()) {
                    return true;
                }
            }
        } else if ("text".equals(tipus)) {
            JScrollPane scroll = (JScrollPane) camp;
            JTextArea area = (JTextArea) scroll.getViewport().getView();
            return !area.getText().trim().isEmpty();
        }
        return false;
    }

    /**
     * Desa la resposta via CtrlPresentacio.
     * @return true si s'ha desat correctament
     */
    protected boolean desarResposta() {
        String idResposta = actions.generarIdResposta();

        try {
            actions.crearResposta(idEnquesta, idResposta);
        } catch (Exception e) {
            mostrarError("Error en crear la resposta: " + e.getMessage());
            return false;
        }

        for (Map<String, String> pregunta : preguntes) {
            JComponent camp = campsResposta.get(pregunta.get("id"));
            String idPregunta = pregunta.get("id");
            String tipus = pregunta.get("tipus");
            
            try {
                if ("numerica".equals(tipus)) {
                    Double valor = obtenirValorNumeric(camp);
                    if (valor != null) {
                        actions.afegirRespostaNumerica(idEnquesta, idResposta, idPregunta, valor);
                    }
                } else if ("seleccio_unica".equals(tipus)) {
                    String valor = obtenirValorSeleccioUnica(camp);
                    if (valor != null) {
                        actions.afegirRespostaSeleccioUnica(idEnquesta, idResposta, idPregunta, valor);
                    }
                } else if ("seleccio_multiple".equals(tipus)) {
                    Set<String> valors = obtenirValorsSeleccioMultiple(camp);
                    if (!valors.isEmpty()) {
                        actions.afegirRespostaSeleccioMultiple(idEnquesta, idResposta, idPregunta, valors);
                    }
                } else if ("text".equals(tipus)) {
                    String valor = obtenirValorText(camp);
                    if (valor != null && !valor.isEmpty()) {
                        actions.afegirRespostaText(idEnquesta, idResposta, idPregunta, valor);
                    }
                }
            } catch (Exception e) {
                mostrarError("Error a la pregunta \"" + pregunta.get("enunciat") + "\":\n" + e.getMessage());
                return false;
            }
        }

        mostrarInfo("Resposta desada correctament amb ID: " + idResposta);
        return true;
    }

    /**
     * Valida un camp numèric i retorna un missatge d'error o null si és vàlid.
     */
    protected String validarCampNumeric(Map<String, String> pregunta, JComponent camp) {
        JPanel panel = (JPanel) camp;
        for (Component c : panel.getComponents()) {
            if (c instanceof JTextField textField) {
                String text = textField.getText().trim();
                if (text.isEmpty()) {
                    textField.setBorder(UIManager.getBorder("TextField.border"));
                    return null;
                }
                try {
                    double valor = Double.parseDouble(text.replace(',', '.'));
                    double min = Double.parseDouble(pregunta.get("min"));
                    double max = Double.parseDouble(pregunta.get("max"));
                    if (valor < min || valor > max) {
                        textField.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
                        return "El valor de \"" + pregunta.get("enunciat") + "\" ha d'estar entre " + min + " i " + max;
                    }
                    textField.setBorder(UIManager.getBorder("TextField.border"));
                    return null;
                } catch (NumberFormatException e) {
                    textField.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
                    return "El valor de \"" + pregunta.get("enunciat") + "\" ha de ser un número vàlid";
                }
            }
        }
        return null;
    }

    /**
     * Obté el valor numèric d'un camp.
     */
    private Double obtenirValorNumeric(JComponent camp) {
        JPanel panel = (JPanel) camp;
        for (Component c : panel.getComponents()) {
            if (c instanceof JTextField textField) {
                String text = textField.getText().trim();
                if (!text.isEmpty()) {
                    return Double.parseDouble(text.replace(',', '.'));
                }
            }
        }
        return null;
    }

    /**
     * Obté el valor de selecció única.
     */
    private String obtenirValorSeleccioUnica(JComponent camp) {
        JPanel panel = (JPanel) camp;
        ButtonGroup grup = (ButtonGroup) panel.getClientProperty("buttonGroup");
        if (grup != null && grup.getSelection() != null) {
            return grup.getSelection().getActionCommand();
        }
        return null;
    }

    /**
     * Obté els valors de selecció múltiple.
     */
    private Set<String> obtenirValorsSeleccioMultiple(JComponent camp) {
        Set<String> seleccions = new HashSet<>();
        JPanel panel = (JPanel) camp;
        for (Component c : panel.getComponents()) {
            if (c instanceof JCheckBox check && check.isSelected()) {
                seleccions.add(check.getText());
            }
        }
        return seleccions;
    }

    /**
     * Obté el valor de text.
     */
    private String obtenirValorText(JComponent camp) {
        JScrollPane scroll = (JScrollPane) camp;
        JTextArea area = (JTextArea) scroll.getViewport().getView();
        return area.getText().trim();
    }

    // Getters per accedir des de subclasses
    protected String getIdEnquesta() {
        return idEnquesta;
    }

    protected List<Map<String, String>> getPreguntes() {
        return preguntes;
    }
}
