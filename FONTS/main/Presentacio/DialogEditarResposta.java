package Presentacio;

import javax.swing.*;
import java.awt.*;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.Arrays;
import java.util.Set;
import java.util.HashSet;

/**
 * Diàleg per editar una resposta existent.
 * 
 * DESACOBLAT: Rep RespostesActions per injecció, no depèn de CtrlPresentacio.
 */
public class DialogEditarResposta extends DialogBase {
    private final RespostesActions actions;
    private final String idEnquesta;
    private final String idResposta;
    private final String titolEnquesta;
    private List<Map<String, String>> preguntes;
    private Map<String, String> dadesResposta;
    private JPanel panelPreguntes;
    private Map<String, JComponent> campsResposta;

    /**
     * Construeix el diàleg per editar una resposta.
     * @param parent finestra pare
     * @param idEnquesta ID de l'enquesta
     * @param idResposta ID de la resposta
     * @param actions interfície d'accions de respostes
     */
    public DialogEditarResposta(JFrame parent, String idEnquesta, String idResposta, RespostesActions actions) {
        super(parent, "Editar Resposta - " + idResposta, true, false);
        this.actions = actions;
        this.idEnquesta = idEnquesta;
        this.idResposta = idResposta;
        Map<String, String> dadesEnquesta = actions.obtenirDadesEnquesta(idEnquesta);
        this.titolEnquesta = dadesEnquesta != null ? dadesEnquesta.get("titol") : "";
        this.preguntes = actions.llistarPreguntes(idEnquesta);
        this.dadesResposta = actions.obtenirDadesResposta(idEnquesta, idResposta);
        this.campsResposta = new HashMap<>();
        inicialitzar();
        carregarDades();
    }

    @Override
    protected String getTitolDialog() {
        return "Editar resposta";
    }

    @Override
    protected JComponent crearCapcalera() {
        return crearCapcaleraDecorada(
            "✏️ Editar resposta: " + idResposta,
            titolEnquesta + " | Les preguntes * són obligatòries",
            new Color(52, 152, 219)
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
        return desarCanvis();
    }

    @Override
    protected String getTextBotoAcceptar() {
        return "Desar Canvis";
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
    private JPanel crearPanelPregunta(int numero, Map<String, String> pregunta) {
        JPanel panel = new JPanel(new BorderLayout(10, 5));
        panel.setBackground(new Color(248, 249, 250));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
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
     * Neteja el camp de resposta segons el tipus.
     */
    private void netejarCampResposta(String tipus, JComponent camp) {
        if ("numerica".equals(tipus)) {
            JPanel panel = (JPanel) camp;
            for (Component c : panel.getComponents()) {
                if (c instanceof JTextField textField) {
                    textField.setText("");
                    textField.setBorder(UIManager.getBorder("TextField.border"));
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
     * Crea el camp de resposta segons el tipus.
     */
    private JComponent crearCampResposta(Map<String, String> pregunta) {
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
     * Carrega les dades existents de la resposta als camps.
     */
    private void carregarDades() {
        if (dadesResposta == null) return;
        
        for (Map<String, String> pregunta : preguntes) {
            String idPregunta = pregunta.get("id");
            String valorResposta = dadesResposta.get(idPregunta);
            if (valorResposta == null || valorResposta.isEmpty()) continue;
            
            JComponent camp = campsResposta.get(idPregunta);
            String tipus = pregunta.get("tipus");
            
            if ("numerica".equals(tipus)) {
                JPanel panel = (JPanel) camp;
                for (Component c : panel.getComponents()) {
                    if (c instanceof JTextField textField) {
                        try {
                            double valor = Double.parseDouble(valorResposta);
                            // Mostrar sense decimals si és enter
                            if (valor == Math.floor(valor)) {
                                textField.setText(String.valueOf((int) Math.floor(valor)));
                            } else {
                                textField.setText(valorResposta);
                            }
                        } catch (NumberFormatException e) {
                            textField.setText(valorResposta);
                        }
                    }
                }
            } else if ("seleccio_unica".equals(tipus)) {
                JPanel panel = (JPanel) camp;
                for (Component c : panel.getComponents()) {
                    if (c instanceof JRadioButton radio && radio.getActionCommand().equals(valorResposta)) {
                        radio.setSelected(true);
                        break;
                    }
                }
            } else if ("seleccio_multiple".equals(tipus)) {
                JPanel panel = (JPanel) camp;
                Set<String> seleccions = new HashSet<>(Arrays.asList(valorResposta.split("\\|")));
                for (Component c : panel.getComponents()) {
                    if (c instanceof JCheckBox check && seleccions.contains(check.getText())) {
                        check.setSelected(true);
                    }
                }
            } else if ("text".equals(tipus)) {
                JScrollPane scroll = (JScrollPane) camp;
                JTextArea area = (JTextArea) scroll.getViewport().getView();
                area.setText(valorResposta);
            }
        }
    }

    /**
     * Desa els canvis realitzats a la resposta via CtrlPresentacio.
     * @return true si s'han desat correctament
     */
    private boolean desarCanvis() {
        // Primer: validar camps numèrics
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
        
        int respostesAfegides = 0;
        
        for (Map<String, String> pregunta : preguntes) {
            String idPregunta = pregunta.get("id");
            String tipus = pregunta.get("tipus");
            JComponent camp = campsResposta.get(idPregunta);
            
            // Eliminar resposta anterior primer
            actions.eliminarRespostaPregunta(idEnquesta, idResposta, idPregunta);
            
            try {
                if ("numerica".equals(tipus)) {
                    Double valor = obtenirValorNumeric(camp);
                    if (valor != null) {
                        actions.afegirRespostaNumerica(idEnquesta, idResposta, idPregunta, valor);
                        respostesAfegides++;
                    } else if ("true".equals(pregunta.get("obligatoria"))) {
                        mostrarAvis("La pregunta \"" + pregunta.get("enunciat") + "\" és obligatòria.");
                        return false;
                    }
                } else if ("seleccio_unica".equals(tipus)) {
                    String valor = obtenirValorSeleccioUnica(camp);
                    if (valor != null) {
                        actions.afegirRespostaSeleccioUnica(idEnquesta, idResposta, idPregunta, valor);
                        respostesAfegides++;
                    } else if ("true".equals(pregunta.get("obligatoria"))) {
                        mostrarAvis("La pregunta \"" + pregunta.get("enunciat") + "\" és obligatòria.");
                        return false;
                    }
                } else if ("seleccio_multiple".equals(tipus)) {
                    Set<String> valors = obtenirValorsSeleccioMultiple(camp);
                    if (!valors.isEmpty()) {
                        actions.afegirRespostaSeleccioMultiple(idEnquesta, idResposta, idPregunta, valors);
                        respostesAfegides++;
                    } else if ("true".equals(pregunta.get("obligatoria"))) {
                        mostrarAvis("La pregunta \"" + pregunta.get("enunciat") + "\" és obligatòria.");
                        return false;
                    }
                } else if ("text".equals(tipus)) {
                    String valor = obtenirValorText(camp);
                    if (valor != null && !valor.isEmpty()) {
                        actions.afegirRespostaText(idEnquesta, idResposta, idPregunta, valor);
                        respostesAfegides++;
                    } else if ("true".equals(pregunta.get("obligatoria"))) {
                        mostrarAvis("La pregunta \"" + pregunta.get("enunciat") + "\" és obligatòria.");
                        return false;
                    }
                }
            } catch (Exception e) {
                mostrarError("Error a la pregunta \"" + pregunta.get("enunciat") + "\":\n" + e.getMessage());
                return false;
            }
        }
        
        if (respostesAfegides == 0) {
            mostrarAvis("Cal respondre almenys una pregunta.");
            return false;
        }
        
        mostrarInfo("Resposta actualitzada correctament.");
        return true;
    }
    
    /**
     * Valida un camp numèric.
     */
    private String validarCampNumeric(Map<String, String> pregunta, JComponent camp) {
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

    private String obtenirValorSeleccioUnica(JComponent camp) {
        JPanel panel = (JPanel) camp;
        ButtonGroup grup = (ButtonGroup) panel.getClientProperty("buttonGroup");
        if (grup != null && grup.getSelection() != null) {
            return grup.getSelection().getActionCommand();
        }
        return null;
    }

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

    private String obtenirValorText(JComponent camp) {
        JScrollPane scroll = (JScrollPane) camp;
        JTextArea area = (JTextArea) scroll.getViewport().getView();
        return area.getText().trim();
    }
}
