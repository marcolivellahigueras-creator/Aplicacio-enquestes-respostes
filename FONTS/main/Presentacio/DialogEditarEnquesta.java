package Presentacio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.Map;

/**
 * Diàleg per editar una enquesta existent, incloent afegir,
 * modificar i eliminar preguntes.
 * 
 * DESACOBLAT: Rep EnquestesActions per injecció, no depèn de CtrlPresentacio.
 */
public class DialogEditarEnquesta extends DialogBase {
    private final EnquestesActions actions;
    private final String idEnquesta;
    private JTextField campTitol;
    private JTextArea campDescripcio;
    private JTable taulaPreguntes;
    private DefaultTableModel modelTaula;
    private boolean modificat = false;

    /**
     * Construeix el diàleg per editar una enquesta.
     * @param parent finestra pare
     * @param idEnquesta ID de l'enquesta a editar
     * @param actions interfície d'accions d'enquestes
     */
    public DialogEditarEnquesta(JFrame parent, String idEnquesta, EnquestesActions actions) {
        super(parent, "Editar Enquesta", true, false);
        this.actions = actions;
        this.idEnquesta = idEnquesta;
        inicialitzar();
        carregarDades();
    }

    @Override
    protected String getTitolDialog() {
        return "Editar Enquesta";
    }

    @Override
    protected JComponent crearContingut() {
        // Panell principal dividit
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setDividerLocation(180);
        splitPane.setResizeWeight(0.35);

        // Part superior: dades de l'enquesta
        JPanel panelDades = crearPanelDades();
        panelDades.setMinimumSize(new Dimension(400, 150));
        splitPane.setTopComponent(panelDades);

        // Part inferior: preguntes
        JPanel panelPreguntes = crearPanelPreguntes();
        splitPane.setBottomComponent(panelPreguntes);

        return splitPane;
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
        return new Dimension(700, 600);
    }

    /**
     * Crea el panell de dades bàsiques de l'enquesta.
     */
    private JPanel crearPanelDades() {
        JPanel panel = crearPanelFormulari();
        panel.setBorder(BorderFactory.createTitledBorder("Dades de l'enquesta"));

        int row = 0;

        // ID (no editable)
        panel.add(crearLabel("ID:"), constraintsLabel(row));
        JLabel labelId = new JLabel(idEnquesta);
        labelId.setFont(ComponentsVisuals.FONT_NORMAL);
        labelId.setForeground(Color.GRAY);
        panel.add(labelId, constraintsCamp(row++));

        // Títol
        panel.add(crearLabel("Títol:"), constraintsLabel(row));
        campTitol = new JTextField(30);
        campTitol.setFont(ComponentsVisuals.FONT_NORMAL);
        panel.add(campTitol, constraintsCamp(row++));

        // Descripció
        GridBagConstraints gbcLblDesc = constraintsLabel(row);
        gbcLblDesc.gridheight = 2;
        panel.add(crearLabel("Descripció:"), gbcLblDesc);

        GridBagConstraints gbcDesc = constraintsCamp(row);
        gbcDesc.fill = GridBagConstraints.BOTH;
        gbcDesc.weighty = 1.0;
        campDescripcio = new JTextArea(3, 20);
        campDescripcio.setFont(ComponentsVisuals.FONT_NORMAL);
        campDescripcio.setLineWrap(true);
        campDescripcio.setWrapStyleWord(true);
        panel.add(new JScrollPane(campDescripcio), gbcDesc);

        return panel;
    }

    /**
     * Crea el panell de gestió de preguntes.
     */
    private JPanel crearPanelPreguntes() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Preguntes"));

        // Taula de preguntes
        String[] columnes = {"#", "Tipus", "Enunciat", "Obligatòria", "Pes"};
        modelTaula = new DefaultTableModel(columnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taulaPreguntes = new JTable(modelTaula);
        taulaPreguntes.setFont(ComponentsVisuals.FONT_PETITA);
        taulaPreguntes.setRowHeight(25);
        taulaPreguntes.getTableHeader().setFont(ComponentsVisuals.FONT_SUBTITOL);
        taulaPreguntes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Configurar amplades
        taulaPreguntes.getColumnModel().getColumn(0).setPreferredWidth(30);
        taulaPreguntes.getColumnModel().getColumn(1).setPreferredWidth(100);
        taulaPreguntes.getColumnModel().getColumn(2).setPreferredWidth(300);
        taulaPreguntes.getColumnModel().getColumn(3).setPreferredWidth(80);
        taulaPreguntes.getColumnModel().getColumn(4).setPreferredWidth(50);

        panel.add(new JScrollPane(taulaPreguntes), BorderLayout.CENTER);

        // Botons de preguntes
        JPanel panelBotons = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        
        panelBotons.add(crearBotoPetit("➕ Afegir", ComponentsVisuals.COLOR_EXIT));
        ((JButton)panelBotons.getComponent(0)).addActionListener(e -> afegirPregunta());
        
        panelBotons.add(crearBotoPetit("✏️ Editar", ComponentsVisuals.COLOR_PRIMARI));
        ((JButton)panelBotons.getComponent(1)).addActionListener(e -> editarPregunta());
        
        panelBotons.add(crearBotoPetit("🗑️ Eliminar", ComponentsVisuals.COLOR_PERILL));
        ((JButton)panelBotons.getComponent(2)).addActionListener(e -> eliminarPregunta());
        
        panelBotons.add(new JSeparator(SwingConstants.VERTICAL));
        
        panelBotons.add(crearBotoPetit("⬆️ Pujar", ComponentsVisuals.COLOR_ESPECIAL));
        ((JButton)panelBotons.getComponent(4)).addActionListener(e -> mourePregunta(-1));
        
        panelBotons.add(crearBotoPetit("⬇️ Baixar", ComponentsVisuals.COLOR_ESPECIAL));
        ((JButton)panelBotons.getComponent(5)).addActionListener(e -> mourePregunta(1));

        panel.add(panelBotons, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Carrega les dades actuals de l'enquesta.
     */
    private void carregarDades() {
        Map<String, String> dades = actions.obtenirDadesEnquesta(idEnquesta);
        if (dades != null) {
            campTitol.setText(dades.get("titol"));
            campDescripcio.setText(dades.get("descripcio"));
        }
        actualitzarTaulaPreguntes();
    }

    /**
     * Actualitza la taula de preguntes.
     */
    private void actualitzarTaulaPreguntes() {
        modelTaula.setRowCount(0);
        List<Map<String, String>> preguntes = actions.llistarPreguntes(idEnquesta);
        for (int i = 0; i < preguntes.size(); i++) {
            Map<String, String> p = preguntes.get(i);
            String tipus = obtenirTipusLlegible(p.get("tipus"));
            Object[] fila = {
                i + 1,
                tipus,
                p.get("enunciat"),
                "true".equals(p.get("obligatoria")) ? "Sí" : "No",
                String.format("%.2f", Double.parseDouble(p.get("pes")))
            };
            modelTaula.addRow(fila);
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

    /**
     * Afegeix una nova pregunta.
     */
    private void afegirPregunta() {
        DialogCrearPregunta dialog = new DialogCrearPregunta((JFrame) getOwner(), idEnquesta, actions);
        dialog.setVisible(true);
        if (dialog.isConfirmat()) {
            actualitzarTaulaPreguntes();
            modificat = true;
        }
    }

    /**
     * Edita la pregunta seleccionada.
     */
    private void editarPregunta() {
        int fila = taulaPreguntes.getSelectedRow();
        if (fila == -1) {
            mostrarAvis("Selecciona una pregunta per editar.");
            return;
        }

        DialogEditarPregunta dialog = new DialogEditarPregunta((JFrame) getOwner(), idEnquesta, fila, actions);
        dialog.setVisible(true);
        
        if (dialog.isConfirmat()) {
            actualitzarTaulaPreguntes();
            modificat = true;
        }
    }

    /**
     * Elimina la pregunta seleccionada.
     */
    private void eliminarPregunta() {
        int fila = taulaPreguntes.getSelectedRow();
        if (fila == -1) {
            mostrarAvis("Selecciona una pregunta per eliminar.");
            return;
        }

        if (confirmarAccio("Estàs segur que vols eliminar aquesta pregunta?", "Confirmar eliminació")) {
            try {
                actions.eliminarPregunta(idEnquesta, fila);
                actualitzarTaulaPreguntes();
                modificat = true;
            } catch (Exception e) {
                mostrarError("Error en eliminar la pregunta: " + e.getMessage());
            }
        }
    }

    /**
     * Mou una pregunta dins de l'ordre.
     */
    private void mourePregunta(int direccio) {
        int fila = taulaPreguntes.getSelectedRow();
        if (fila == -1) {
            mostrarAvis("Selecciona una pregunta per moure.");
            return;
        }

        List<Map<String, String>> preguntes = actions.llistarPreguntes(idEnquesta);
        int novaPosicio = fila + direccio;
        
        if (novaPosicio < 0 || novaPosicio >= preguntes.size()) {
            return;
        }

        try {
            String idPregunta = preguntes.get(fila).get("id");
            actions.mourePregunta(idEnquesta, idPregunta, novaPosicio);
            actualitzarTaulaPreguntes();
            taulaPreguntes.setRowSelectionInterval(novaPosicio, novaPosicio);
            modificat = true;
        } catch (Exception e) {
            mostrarError("Error en moure la pregunta: " + e.getMessage());
        }
    }

    /**
     * Desa els canvis realitzats.
     * @return true si s'han desat correctament
     */
    private boolean desarCanvis() {
        String titol = campTitol.getText().trim();
        String descripcio = campDescripcio.getText().trim();

        if (!validarCampNoEmpty(campTitol, "Títol")) {
            return false;
        }

        try {
            actions.actualitzarEnquesta(idEnquesta, titol, descripcio);
            modificat = true;
            mostrarInfo("Canvis desats correctament.");
            return true;
        } catch (Exception e) {
            mostrarError("Error en desar els canvis: " + e.getMessage());
            return false;
        }
    }

    /**
     * Indica si s'han realitzat modificacions.
     */
    public boolean isModificat() {
        return modificat;
    }
}
