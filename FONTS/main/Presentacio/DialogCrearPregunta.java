package Presentacio;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Diàleg per crear una nova pregunta dins d'una enquesta.
 * 
 * DESACOBLAT: Rep EnquestesActions per injecció, no depèn de CtrlPresentacio.
 */
public class DialogCrearPregunta extends DialogBase {
    private final EnquestesActions actions;
    private final String idEnquesta;
    
    private JComboBox<String> comboTipus;
    private JTextArea campEnunciat;
    private JCheckBox checkObligatoria;
    private JSpinner spinnerPes;
    private JPanel panelOpcions;
    private CardLayout cardLayout;
    
    // Camps específics per tipus
    private JSpinner spinnerMin;
    private JSpinner spinnerMax;
    private JCheckBox checkMinActiu;
    private JCheckBox checkMaxActiu;
    private LlistaEditable llistaOpcions;
    private LlistaEditable llistaOpcionsMultiple;
    private JSpinner spinnerMinSeleccions;
    private JSpinner spinnerMaxSeleccions;
    private JCheckBox checkMinSeleccionsActiu;
    private JCheckBox checkMaxSeleccionsActiu;
    private JCheckBox checkOrdreImporta;
    private JSpinner spinnerLimitCaracters;
    private JCheckBox checkLimitCaractersActiu;

    /**
     * Construeix el diàleg per crear una nova pregunta.
     * @param parent finestra pare
     * @param idEnquesta ID de l'enquesta
     * @param actions interfície d'accions d'enquestes
     */
    public DialogCrearPregunta(JFrame parent, String idEnquesta, EnquestesActions actions) {
        super(parent, "Nova Pregunta", true, false);
        this.actions = actions;
        this.idEnquesta = idEnquesta;
        inicialitzar();
    }

    @Override
    protected String getTitolDialog() {
        return "Afegir Nova Pregunta";
    }

    @Override
    protected JComponent crearContingut() {
        JPanel formPanel = crearPanelFormulari();

        int row = 0;

        // Tipus de pregunta
        formPanel.add(crearLabel("Tipus:"), constraintsLabel(row));
        String[] tipus = {"Numèrica", "Selecció Única", "Selecció Múltiple", "Text Lliure"};
        comboTipus = new JComboBox<>(tipus);
        comboTipus.setFont(ComponentsVisuals.FONT_NORMAL);
        comboTipus.addActionListener(e -> actualitzarPanelOpcions());
        formPanel.add(comboTipus, constraintsCamp(row++));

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
        checkObligatoria.setSelected(true);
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
        panelOpcions = crearPanelOpcions();
        formPanel.add(panelOpcions, gbcOpcions);

        // Mostrar panel inicial
        actualitzarPanelOpcions();

        return formPanel;
    }

    @Override
    protected boolean processar() {
        return crear();
    }

    @Override
    protected String getTextBotoAcceptar() {
        return "Afegir Pregunta";
    }

    @Override
    protected Dimension getMidaMinima() {
        return new Dimension(500, 450);
    }

    /**
     * Crea el panell amb les opcions específiques de cada tipus.
     */
    private JPanel crearPanelOpcions() {
        cardLayout = new CardLayout();
        JPanel panel = new JPanel(cardLayout);
        panel.setBorder(BorderFactory.createTitledBorder("Opcions específiques"));

        // Numèrica
        JPanel panelNum = new JPanel(new GridBagLayout());
        GridBagConstraints gbcNum = new GridBagConstraints();
        gbcNum.insets = new Insets(5, 5, 5, 5);
        gbcNum.anchor = GridBagConstraints.WEST;
        
        gbcNum.gridx = 0; gbcNum.gridy = 0;
        checkMinActiu = new JCheckBox("Valor mínim:");
        checkMinActiu.setSelected(true);
        checkMinActiu.addActionListener(e -> spinnerMin.setEnabled(checkMinActiu.isSelected()));
        panelNum.add(checkMinActiu, gbcNum);
        
        gbcNum.gridx = 1;
        spinnerMin = new JSpinner(new SpinnerNumberModel(0.0, -1000000.0, 1000000.0, 1.0));
        spinnerMin.setPreferredSize(new Dimension(100, 25));
        panelNum.add(spinnerMin, gbcNum);
        
        gbcNum.gridx = 2;
        checkMaxActiu = new JCheckBox("Valor màxim:");
        checkMaxActiu.setSelected(true);
        checkMaxActiu.addActionListener(e -> spinnerMax.setEnabled(checkMaxActiu.isSelected()));
        panelNum.add(checkMaxActiu, gbcNum);
        
        gbcNum.gridx = 3;
        spinnerMax = new JSpinner(new SpinnerNumberModel(100.0, -1000000.0, 1000000.0, 1.0));
        spinnerMax.setPreferredSize(new Dimension(100, 25));
        panelNum.add(spinnerMax, gbcNum);
        
        panel.add(panelNum, "Numèrica");

        // Selecció Única
        JPanel panelSeleccioUnica = crearPanelOpcionsSeleccioUnica();
        panel.add(panelSeleccioUnica, "Selecció Única");

        // Selecció Múltiple
        JPanel panelSeleccioMultiple = crearPanelOpcionsSeleccioMultiple();
        panel.add(panelSeleccioMultiple, "Selecció Múltiple");

        // Text Lliure
        JPanel panelText = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        checkLimitCaractersActiu = new JCheckBox("Límit de caràcters:");
        checkLimitCaractersActiu.setSelected(true);
        spinnerLimitCaracters = new JSpinner(new SpinnerNumberModel(1000, 1, 10000, 50));
        spinnerLimitCaracters.setPreferredSize(new Dimension(100, 25));
        checkLimitCaractersActiu.addActionListener(e -> spinnerLimitCaracters.setEnabled(checkLimitCaractersActiu.isSelected()));
        panelText.add(checkLimitCaractersActiu);
        panelText.add(spinnerLimitCaracters);
        panel.add(panelText, "Text Lliure");

        return panel;
    }

    /**
     * Crea un panell per opcions de selecció única amb checkbox d'ordre.
     */
    private JPanel crearPanelOpcionsSeleccioUnica() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        
        // Part superior: configuració d'ordre
        JPanel panelConfig = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        checkOrdreImporta = new JCheckBox("L'ordre de les opcions importa (escala)");
        checkOrdreImporta.setSelected(false);
        panelConfig.add(checkOrdreImporta);
        panel.add(panelConfig, BorderLayout.NORTH);
        
        // Part inferior: llista editable d'opcions
        llistaOpcions = new LlistaEditable("Opcions de selecció", true);
        panel.add(llistaOpcions, BorderLayout.CENTER);
        
        return panel;
    }

    /**
     * Crea un panell per opcions de selecció múltiple amb configuració de quantes es poden triar.
     */
    private JPanel crearPanelOpcionsSeleccioMultiple() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        
        // Part superior: configuració de quantes opcions es poden triar
        JPanel panelConfig = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        
        checkMinSeleccionsActiu = new JCheckBox("Mínim seleccions:");
        checkMinSeleccionsActiu.setSelected(false);
        spinnerMinSeleccions = new JSpinner(new SpinnerNumberModel(1, 0, 100, 1));
        spinnerMinSeleccions.setPreferredSize(new Dimension(60, 25));
        spinnerMinSeleccions.setEnabled(false);
        checkMinSeleccionsActiu.addActionListener(e -> spinnerMinSeleccions.setEnabled(checkMinSeleccionsActiu.isSelected()));
        
        checkMaxSeleccionsActiu = new JCheckBox("Màxim seleccions:");
        checkMaxSeleccionsActiu.setSelected(false);
        spinnerMaxSeleccions = new JSpinner(new SpinnerNumberModel(5, 1, 100, 1));
        spinnerMaxSeleccions.setPreferredSize(new Dimension(60, 25));
        spinnerMaxSeleccions.setEnabled(false);
        checkMaxSeleccionsActiu.addActionListener(e -> spinnerMaxSeleccions.setEnabled(checkMaxSeleccionsActiu.isSelected()));
        
        panelConfig.add(checkMinSeleccionsActiu);
        panelConfig.add(spinnerMinSeleccions);
        panelConfig.add(checkMaxSeleccionsActiu);
        panelConfig.add(spinnerMaxSeleccions);
        
        panel.add(panelConfig, BorderLayout.NORTH);
        
        // Part inferior: llista editable d'opcions
        llistaOpcionsMultiple = new LlistaEditable("Opcions de selecció", true);
        panel.add(llistaOpcionsMultiple, BorderLayout.CENTER);
        
        return panel;
    }

    /**
     * Actualitza el panell d'opcions segons el tipus seleccionat.
     */
    private void actualitzarPanelOpcions() {
        String tipus = (String) comboTipus.getSelectedItem();
        cardLayout.show(panelOpcions, tipus);
    }

    /**
     * Valida i crea la pregunta via CtrlPresentacio.
     * @return true si s'ha creat correctament
     */
    private boolean crear() {
        String enunciat = campEnunciat.getText().trim();
        if (!validarAreaNoEmpty(campEnunciat, "Enunciat")) {
            return false;
        }

        String tipus = (String) comboTipus.getSelectedItem();
        boolean obligatoria = checkObligatoria.isSelected();
        double pes = (double) spinnerPes.getValue();

        try {
            String idPregunta = actions.generarIdPregunta();
            
            switch (tipus) {
                case "Numèrica":
                    double min = checkMinActiu.isSelected() ? (double) spinnerMin.getValue() : Double.MIN_VALUE;
                    double max = checkMaxActiu.isSelected() ? (double) spinnerMax.getValue() : Double.MAX_VALUE;
                    if (checkMinActiu.isSelected() && checkMaxActiu.isSelected() && min >= max) {
                        throw new IllegalArgumentException("El valor mínim ha de ser menor que el màxim");
                    }
                    actions.afegirPreguntaNumerica(idEnquesta, idPregunta, enunciat, obligatoria, min, max, pes);
                    break;
                    
                case "Selecció Única":
                    List<String> opcionsUnica = llistaOpcions.getElements();
                    if (opcionsUnica.isEmpty()) {
                        throw new IllegalArgumentException("Cal definir almenys una opció");
                    }
                    boolean ordreImporta = checkOrdreImporta.isSelected();
                    actions.afegirPreguntaSeleccioUnica(idEnquesta, idPregunta, enunciat, obligatoria, 
                                                                 opcionsUnica, ordreImporta, pes);
                    break;
                    
                case "Selecció Múltiple":
                    List<String> opcionsMultiple = llistaOpcionsMultiple.getElements();
                    if (opcionsMultiple.isEmpty()) {
                        throw new IllegalArgumentException("Cal definir almenys una opció");
                    }
                    int minSeleccions = checkMinSeleccionsActiu.isSelected() ? (int) spinnerMinSeleccions.getValue() : 0;
                    int maxSeleccions = checkMaxSeleccionsActiu.isSelected() ? (int) spinnerMaxSeleccions.getValue() : opcionsMultiple.size();
                    if (checkMinSeleccionsActiu.isSelected() && checkMaxSeleccionsActiu.isSelected() && minSeleccions > maxSeleccions) {
                        throw new IllegalArgumentException("El mínim de seleccions ha de ser menor o igual que el màxim");
                    }
                    actions.afegirPreguntaSeleccioMultiple(idEnquesta, idPregunta, enunciat, obligatoria, 
                                                                    opcionsMultiple, minSeleccions, maxSeleccions, pes);
                    break;
                    
                case "Text Lliure":
                default:
                    int limitCaracters = checkLimitCaractersActiu.isSelected() ? (int) spinnerLimitCaracters.getValue() : Integer.MAX_VALUE;
                    actions.afegirPreguntaText(idEnquesta, idPregunta, enunciat, obligatoria, limitCaracters, pes);
                    break;
            }
            return true;
        } catch (Exception e) {
            mostrarError("Error en crear la pregunta: " + e.getMessage());
            return false;
        }
    }
}
