package Presentacio;

import javax.swing.*;
import java.awt.*;
import java.util.Map;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

/**
 * Diàleg per editar una pregunta existent.
 * 
 * DESACOBLAT: Rep EnquestesActions per injecció, no depèn de CtrlPresentacio.
 */
public class DialogEditarPregunta extends DialogBase {
    private final EnquestesActions actions;
    private final String idEnquesta;
    private final int indexPregunta;
    private Map<String, String> dadesPregunta;
    
    private JTextArea campEnunciat;
    private JCheckBox checkObligatoria;
    private JSpinner spinnerPes;
    
    // Camps específics per tipus numèric
    private JSpinner spinnerMin;
    private JSpinner spinnerMax;
    private JCheckBox checkMinActiu;
    private JCheckBox checkMaxActiu;
    
    // Camps per selecció
    private LlistaEditable llistaOpcions;
    
    // Camps per selecció múltiple
    private JSpinner spinnerMinSeleccions;
    private JSpinner spinnerMaxSeleccions;
    private JCheckBox checkMinSeleccionsActiu;
    private JCheckBox checkMaxSeleccionsActiu;
    
    // Camps per text lliure
    private JSpinner spinnerLimitCaracters;
    private JCheckBox checkLimitCaractersActiu;

    /**
     * Construeix el diàleg per editar una pregunta per índex.
     * @param parent finestra pare
     * @param idEnquesta ID de l'enquesta
     * @param indexPregunta índex de la pregunta a editar
     * @param actions interfície d'accions d'enquestes
     */
    public DialogEditarPregunta(JFrame parent, String idEnquesta, int indexPregunta, EnquestesActions actions) {
        super(parent, "Editar Pregunta", true, false);
        this.actions = actions;
        this.idEnquesta = idEnquesta;
        this.indexPregunta = indexPregunta;
        this.dadesPregunta = actions.obtenirDadesPreguntaPerIndex(idEnquesta, indexPregunta);
        inicialitzar();
        carregarDades();
    }

    @Override
    protected String getTitolDialog() {
        String tipus = dadesPregunta != null ? obtenirTipusLlegible(dadesPregunta.get("tipus")) : "Desconegut";
        return "Editar Pregunta (" + tipus + ")";
    }

    @Override
    protected JComponent crearContingut() {
        JPanel formPanel = crearPanelFormulari();

        int row = 0;

        // Enunciat
        formPanel.add(crearLabel("Enunciat:"), constraintsLabel(row));
        GridBagConstraints gbcEnunciat = constraintsCamp(row++);
        gbcEnunciat.fill = GridBagConstraints.BOTH;
        gbcEnunciat.weighty = 0.3;
        campEnunciat = new JTextArea(3, 30);
        campEnunciat.setFont(ComponentsVisuals.FONT_NORMAL);
        campEnunciat.setLineWrap(true);
        campEnunciat.setWrapStyleWord(true);
        formPanel.add(new JScrollPane(campEnunciat), gbcEnunciat);

        // Obligatòria
        formPanel.add(crearLabel("Obligatòria:"), constraintsLabel(row));
        checkObligatoria = new JCheckBox();
        formPanel.add(checkObligatoria, constraintsCamp(row++));

        // Pes
        formPanel.add(crearLabel("Pes (0-1):"), constraintsLabel(row));
        spinnerPes = new JSpinner(new SpinnerNumberModel(1.0, 0.0, 1.0, 0.1));
        spinnerPes.setFont(ComponentsVisuals.FONT_NORMAL);
        spinnerPes.setPreferredSize(new Dimension(100, 25));
        formPanel.add(spinnerPes, constraintsCamp(row++));

        // Panel d'opcions específiques segons tipus
        GridBagConstraints gbcOpcions = new GridBagConstraints();
        gbcOpcions.gridx = 0;
        gbcOpcions.gridy = row;
        gbcOpcions.gridwidth = 2;
        gbcOpcions.fill = GridBagConstraints.BOTH;
        gbcOpcions.weighty = 0.7;
        gbcOpcions.insets = new Insets(8, 5, 8, 5);
        JPanel panelOpcions = crearPanelOpcionsEspecifiques();
        if (panelOpcions != null) {
            formPanel.add(panelOpcions, gbcOpcions);
        }

        return formPanel;
    }

    @Override
    protected boolean processar() {
        return desar();
    }

    @Override
    protected String getTextBotoAcceptar() {
        return "Desar Canvis";
    }

    @Override
    protected Dimension getMidaMinima() {
        return new Dimension(500, 400);
    }

    /**
     * Crea el panell d'opcions específiques segons el tipus de pregunta.
     */
    private JPanel crearPanelOpcionsEspecifiques() {
        if (dadesPregunta == null) return null;
        
        String tipus = dadesPregunta.get("tipus");
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createTitledBorder("Opcions específiques"));

        if ("numerica".equals(tipus)) {
            panel.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.anchor = GridBagConstraints.WEST;
            
            gbc.gridx = 0; gbc.gridy = 0;
            checkMinActiu = new JCheckBox("Valor mínim:");
            checkMinActiu.addActionListener(e -> spinnerMin.setEnabled(checkMinActiu.isSelected()));
            panel.add(checkMinActiu, gbc);
            
            gbc.gridx = 1;
            spinnerMin = new JSpinner(new SpinnerNumberModel(0.0, -1000000.0, 1000000.0, 1.0));
            spinnerMin.setPreferredSize(new Dimension(100, 25));
            panel.add(spinnerMin, gbc);
            
            gbc.gridx = 2;
            checkMaxActiu = new JCheckBox("Valor màxim:");
            checkMaxActiu.addActionListener(e -> spinnerMax.setEnabled(checkMaxActiu.isSelected()));
            panel.add(checkMaxActiu, gbc);
            
            gbc.gridx = 3;
            spinnerMax = new JSpinner(new SpinnerNumberModel(100.0, -1000000.0, 1000000.0, 1.0));
            spinnerMax.setPreferredSize(new Dimension(100, 25));
            panel.add(spinnerMax, gbc);
            
        } else if ("seleccio_unica".equals(tipus)) {
            panel.setLayout(new BorderLayout(5, 5));
            llistaOpcions = new LlistaEditable("Opcions de selecció", true);
            panel.add(llistaOpcions, BorderLayout.CENTER);
            
        } else if ("seleccio_multiple".equals(tipus)) {
            panel.setLayout(new BorderLayout(5, 5));
            
            // Config de seleccions
            JPanel panelConfig = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
            checkMinSeleccionsActiu = new JCheckBox("Mínim seleccions:");
            spinnerMinSeleccions = new JSpinner(new SpinnerNumberModel(0, 0, 100, 1));
            spinnerMinSeleccions.setPreferredSize(new Dimension(60, 25));
            checkMinSeleccionsActiu.addActionListener(e -> spinnerMinSeleccions.setEnabled(checkMinSeleccionsActiu.isSelected()));
            
            checkMaxSeleccionsActiu = new JCheckBox("Màxim seleccions:");
            spinnerMaxSeleccions = new JSpinner(new SpinnerNumberModel(5, 1, 100, 1));
            spinnerMaxSeleccions.setPreferredSize(new Dimension(60, 25));
            checkMaxSeleccionsActiu.addActionListener(e -> spinnerMaxSeleccions.setEnabled(checkMaxSeleccionsActiu.isSelected()));
            
            panelConfig.add(checkMinSeleccionsActiu);
            panelConfig.add(spinnerMinSeleccions);
            panelConfig.add(checkMaxSeleccionsActiu);
            panelConfig.add(spinnerMaxSeleccions);
            
            panel.add(panelConfig, BorderLayout.NORTH);
            
            // Opcions amb LlistaEditable
            llistaOpcions = new LlistaEditable("Opcions de selecció", true);
            panel.add(llistaOpcions, BorderLayout.CENTER);
            
        } else if ("text".equals(tipus)) {
            panel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
            checkLimitCaractersActiu = new JCheckBox("Límit de caràcters:");
            spinnerLimitCaracters = new JSpinner(new SpinnerNumberModel(1000, 1, 10000, 50));
            spinnerLimitCaracters.setPreferredSize(new Dimension(100, 25));
            checkLimitCaractersActiu.addActionListener(e -> spinnerLimitCaracters.setEnabled(checkLimitCaractersActiu.isSelected()));
            panel.add(checkLimitCaractersActiu);
            panel.add(spinnerLimitCaracters);
        } else {
            return null;
        }

        return panel;
    }

    /**
     * Carrega les dades de la pregunta als camps.
     */
    private void carregarDades() {
        if (dadesPregunta == null) return;
        
        campEnunciat.setText(dadesPregunta.get("enunciat"));
        checkObligatoria.setSelected("true".equals(dadesPregunta.get("obligatoria")));
        spinnerPes.setValue(Double.parseDouble(dadesPregunta.get("pes")));

        String tipus = dadesPregunta.get("tipus");
        
        if ("numerica".equals(tipus)) {
            double min = Double.parseDouble(dadesPregunta.get("min"));
            double max = Double.parseDouble(dadesPregunta.get("max"));
            
            boolean minActiu = min > -999999;
            boolean maxActiu = max < 999999;
            
            checkMinActiu.setSelected(minActiu);
            checkMaxActiu.setSelected(maxActiu);
            spinnerMin.setValue(minActiu ? min : 0.0);
            spinnerMax.setValue(maxActiu ? max : 100.0);
            spinnerMin.setEnabled(minActiu);
            spinnerMax.setEnabled(maxActiu);
            
        } else if ("seleccio_unica".equals(tipus)) {
            String opcionsStr = dadesPregunta.get("opcions");
            if (opcionsStr != null && !opcionsStr.isEmpty()) {
                List<String> opcions = Arrays.asList(opcionsStr.split("\\|"));
                llistaOpcions.setElements(new ArrayList<>(opcions));
            }
            
        } else if ("seleccio_multiple".equals(tipus)) {
            String opcionsStr = dadesPregunta.get("opcions");
            if (opcionsStr != null && !opcionsStr.isEmpty()) {
                List<String> opcions = Arrays.asList(opcionsStr.split("\\|"));
                llistaOpcions.setElements(new ArrayList<>(opcions));
            }
            
            int minSel = Integer.parseInt(dadesPregunta.get("minSeleccions"));
            int maxSel = Integer.parseInt(dadesPregunta.get("maxSeleccions"));
            String opcionsStr2 = dadesPregunta.get("opcions");
            int numOpcions = opcionsStr2 != null ? opcionsStr2.split("\\|").length : 0;
            
            boolean minSelActiu = minSel > 0;
            boolean maxSelActiu = maxSel < numOpcions;
            
            checkMinSeleccionsActiu.setSelected(minSelActiu);
            checkMaxSeleccionsActiu.setSelected(maxSelActiu);
            spinnerMinSeleccions.setValue(minSel);
            spinnerMaxSeleccions.setValue(maxSel);
            spinnerMinSeleccions.setEnabled(minSelActiu);
            spinnerMaxSeleccions.setEnabled(maxSelActiu);
            
        } else if ("text".equals(tipus)) {
            String maxCaractersStr = dadesPregunta.get("maxCaracters");
            if (maxCaractersStr != null) {
                int limitCaracters = Integer.parseInt(maxCaractersStr);
                boolean limitActiu = limitCaracters < Integer.MAX_VALUE;
                
                checkLimitCaractersActiu.setSelected(limitActiu);
                spinnerLimitCaracters.setValue(limitActiu ? limitCaracters : 1000);
                spinnerLimitCaracters.setEnabled(limitActiu);
            }
        }
    }

    /**
     * Desa els canvis realitzats a la pregunta via CtrlPresentacio.
     * @return true si s'ha desat correctament
     */
    private boolean desar() {
        String enunciat = campEnunciat.getText().trim();
        if (!validarAreaNoEmpty(campEnunciat, "Enunciat")) {
            return false;
        }

        boolean obligatoria = checkObligatoria.isSelected();
        double pes = (double) spinnerPes.getValue();
        String tipus = dadesPregunta != null ? dadesPregunta.get("tipus") : "";

        try {
            if ("numerica".equals(tipus)) {
                double min = checkMinActiu.isSelected() ? (double) spinnerMin.getValue() : -1000000;
                double max = checkMaxActiu.isSelected() ? (double) spinnerMax.getValue() : 1000000;
                if (checkMinActiu.isSelected() && checkMaxActiu.isSelected() && min >= max) {
                    throw new IllegalArgumentException("El valor mínim ha de ser menor que el màxim");
                }
                actions.actualitzarPreguntaNumerica(idEnquesta, indexPregunta, enunciat, obligatoria, pes, min, max);
                
            } else if ("seleccio_unica".equals(tipus)) {
                List<String> opcions = llistaOpcions.getElements();
                if (opcions.isEmpty()) {
                    throw new IllegalArgumentException("Cal definir almenys una opció");
                }
                actions.actualitzarPreguntaSeleccioUnica(idEnquesta, indexPregunta, enunciat, obligatoria, pes, opcions);
                
            } else if ("seleccio_multiple".equals(tipus)) {
                List<String> opcions = llistaOpcions.getElements();
                if (opcions.isEmpty()) {
                    throw new IllegalArgumentException("Cal definir almenys una opció");
                }
                int minSel = checkMinSeleccionsActiu.isSelected() ? (int) spinnerMinSeleccions.getValue() : 0;
                int maxSel = checkMaxSeleccionsActiu.isSelected() ? (int) spinnerMaxSeleccions.getValue() : opcions.size();
                if (checkMinSeleccionsActiu.isSelected() && checkMaxSeleccionsActiu.isSelected() && minSel > maxSel) {
                    throw new IllegalArgumentException("El mínim de seleccions ha de ser menor o igual que el màxim");
                }
                actions.actualitzarPreguntaSeleccioMultiple(idEnquesta, indexPregunta, enunciat, obligatoria, pes, opcions, minSel, maxSel);
                
            } else if ("text".equals(tipus)) {
                int limitCaracters = checkLimitCaractersActiu.isSelected() ? (int) spinnerLimitCaracters.getValue() : Integer.MAX_VALUE;
                actions.actualitzarPreguntaText(idEnquesta, indexPregunta, enunciat, obligatoria, pes, limitCaracters);
                
            } else {
                // Altres tipus sense opcions específiques
                actions.actualitzarPregunta(idEnquesta, indexPregunta, enunciat, obligatoria, pes);
            }

            return true;
            
        } catch (Exception e) {
            mostrarError("Error en desar els canvis: " + e.getMessage());
            return false;
        }
    }

    /**
     * Converteix el tipus de pregunta a text llegible.
     */
    private String obtenirTipusLlegible(String tipus) {
        if (tipus == null) return "Desconegut";
        switch (tipus) {
            case "numerica": return "Numèrica";
            case "seleccio_unica": return "Selecció Única";
            case "seleccio_multiple": return "Selecció Múltiple";
            case "text": return "Text Lliure";
            default: return "Desconegut";
        }
    }
}
