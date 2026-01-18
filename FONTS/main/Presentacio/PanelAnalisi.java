package Presentacio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Panell per a l'anàlisi de dades mitjançant clustering K-means.
 * Permet configurar i executar l'algorisme i visualitzar resultats.
 * 
 * DESACOBLAT: No coneix CtrlPresentacio directament. Utilitza la interfície
 * AnalisiActions que li és injectada pel coordinador (MainFrame).
 * Això fa el panell independent, testejable i reusable.
 */
public class PanelAnalisi extends JPanel {
    private final AnalisiActions actions;
    
    private JComboBox<ComboBoxItem> comboEnquestes;
    private JSpinner spinnerK;
    private JSpinner spinnerMaxIteracions;
    private JSpinner spinnerTolerancia;
    private JCheckBox checkKmeansPlusPlus;
    private JButton btnExecutar;
    private JButton btnSeleccioK;
    private JButton btnExportar;
    
    private JPanel panelResultats;
    private JTable taulaClusters;
    private DefaultTableModel modelTaulaClusters;
    private JPanel panelMetriques;
    private JLabel labelEstatAnalisi;

    /**
     * Construeix el panell d'anàlisi.
     * @param actions interfície per executar les accions d'anàlisi
     */
    public PanelAnalisi(AnalisiActions actions) {
        this.actions = actions;
        inicialitzarComponents();
        actualitzarDades();
    }
    
    /**
     * Obté el frame pare per als diàlegs.
     */
    private Frame getParentFrame() {
        return (Frame) SwingUtilities.getWindowAncestor(this);
    }

    /**
     * Inicialitza tots els components de la interfície.
     */
    private void inicialitzarComponents() {
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(Color.WHITE);

        // Títol
        JLabel titol = new JLabel("Anàlisi de Clustering K-means");
        titol.setFont(new Font("SansSerif", Font.BOLD, 20));
        titol.setForeground(new Color(44, 62, 80));
        titol.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        add(titol, BorderLayout.NORTH);

        // Panel principal dividit
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(400);
        splitPane.setResizeWeight(0.4);
        
        // Panel esquerre: configuració
        JPanel panelConfiguracio = crearPanelConfiguracio();
        splitPane.setLeftComponent(panelConfiguracio);
        
        // Panel dret: resultats
        panelResultats = crearPanelResultats();
        splitPane.setRightComponent(panelResultats);
        
        add(splitPane, BorderLayout.CENTER);
    }

    /**
     * Crea el panell de configuració del clustering.
     */
    private JPanel crearPanelConfiguracio() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(248, 249, 250));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Títol de la secció
        JLabel titolConfig = new JLabel("⚙️ Configuració del Clustering");
        titolConfig.setFont(new Font("SansSerif", Font.BOLD, 16));
        titolConfig.setForeground(new Color(52, 73, 94));
        panel.add(titolConfig, BorderLayout.NORTH);

        // Formulari de configuració
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // Selector d'enquesta
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(crearLabel("Enquesta:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.weightx = 1.0;
        comboEnquestes = new JComboBox<>();
        comboEnquestes.setFont(new Font("SansSerif", Font.PLAIN, 13));
        comboEnquestes.addActionListener(e -> actualitzarInfoEnquesta());
        formPanel.add(comboEnquestes, gbc);

        // Info enquesta
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        labelEstatAnalisi = new JLabel("");
        labelEstatAnalisi.setFont(new Font("SansSerif", Font.ITALIC, 12));
        labelEstatAnalisi.setForeground(Color.GRAY);
        formPanel.add(labelEstatAnalisi, gbc);
        row++;
        gbc.gridwidth = 1;

        // Nombre de clusters (K)
        gbc.gridx = 0; gbc.gridy = row;
        gbc.weightx = 0;
        formPanel.add(crearLabel("Nombre de clusters (K):"), gbc);
        
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.weightx = 1.0;
        spinnerK = new JSpinner(new SpinnerNumberModel(3, 1, null, 1));
        spinnerK.setFont(new Font("SansSerif", Font.PLAIN, 13));
        formPanel.add(spinnerK, gbc);

        // Màxim d'iteracions
        gbc.gridx = 0; gbc.gridy = row;
        gbc.weightx = 0;
        formPanel.add(crearLabel("Màxim d'iteracions:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.weightx = 1.0;
        spinnerMaxIteracions = new JSpinner(new SpinnerNumberModel(100, 10, null, 10));
        spinnerMaxIteracions.setFont(new Font("SansSerif", Font.PLAIN, 13));
        formPanel.add(spinnerMaxIteracions, gbc);

        // Tolerància
        gbc.gridx = 0; gbc.gridy = row;
        gbc.weightx = 0;
        formPanel.add(crearLabel("Tolerància convergència:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.weightx = 1.0;
        spinnerTolerancia = new JSpinner(new SpinnerNumberModel(0.001, 0.0001, 1.0, 0.001));
        spinnerTolerancia.setFont(new Font("SansSerif", Font.PLAIN, 13));
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(spinnerTolerancia, "0.0000");
        spinnerTolerancia.setEditor(editor);
        formPanel.add(spinnerTolerancia, gbc);

        // Checkbox K-means++
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        checkKmeansPlusPlus = new JCheckBox("Utilitzar K-means++ (millor inicialització)");
        checkKmeansPlusPlus.setFont(new Font("SansSerif", Font.PLAIN, 13));
        checkKmeansPlusPlus.setSelected(true);
        checkKmeansPlusPlus.setOpaque(false);
        formPanel.add(checkKmeansPlusPlus, gbc);
        row++;
        gbc.gridwidth = 1;

        panel.add(formPanel, BorderLayout.CENTER);

        // Botons
        JPanel panelBotons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBotons.setOpaque(false);

        btnExecutar = crearBoto("▶️ Executar K-means", new Color(46, 204, 113));
        btnExecutar.addActionListener(e -> executarKmeans());
        
        btnSeleccioK = crearBoto("🔍 Selecció Auto K", new Color(52, 152, 219));
        btnSeleccioK.addActionListener(e -> seleccionarKAutomaticament());
        
        btnExportar = crearBoto("📤 Exportar Resultats", new Color(44, 62, 80));
        btnExportar.addActionListener(e -> exportarResultats());
        btnExportar.setEnabled(false);

        panelBotons.add(btnExecutar);
        panelBotons.add(btnSeleccioK);
        panelBotons.add(btnExportar);

        panel.add(panelBotons, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Crea el panell de resultats.
     */
    private JPanel crearPanelResultats() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199)),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        // Títol
        JLabel titolResultats = new JLabel("📊 Resultats de l'Anàlisi");
        titolResultats.setFont(new Font("SansSerif", Font.BOLD, 16));
        titolResultats.setForeground(new Color(52, 73, 94));
        panel.add(titolResultats, BorderLayout.NORTH);

        // Split vertical per taula i mètriques
        JSplitPane splitVertical = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitVertical.setDividerLocation(250);
        splitVertical.setResizeWeight(0.55);

        // Taula de clusters
        String[] columnes = {"Cluster", "Nº Elements", "SSE"};
        modelTaulaClusters = new DefaultTableModel(columnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        taulaClusters = new JTable(modelTaulaClusters);
        taulaClusters.setFont(new Font("SansSerif", Font.PLAIN, 13));
        taulaClusters.setRowHeight(28);
        taulaClusters.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        taulaClusters.getTableHeader().setBackground(new Color(52, 73, 94));
        taulaClusters.getTableHeader().setForeground(Color.WHITE);
        
        // Listener per mostrar membres del cluster
        taulaClusters.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarMembresCluster();
            }
        });
        
        JScrollPane scrollTaula = new JScrollPane(taulaClusters);
        scrollTaula.setBorder(BorderFactory.createTitledBorder("Clusters generats"));
        splitVertical.setTopComponent(scrollTaula);

        // Panell de mètriques visual
        panelMetriques = crearPanelMetriquesInicial();
        splitVertical.setBottomComponent(panelMetriques);

        panel.add(splitVertical, BorderLayout.CENTER);

        return panel;
    }
    
    /**
     * Crea el panell de mètriques inicial (abans d'executar).
     */
    private JPanel crearPanelMetriquesInicial() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(248, 249, 250));
        
        JLabel lblMissatge = new JLabel("Executa l'algorisme K-means per veure els resultats...", SwingConstants.CENTER);
        lblMissatge.setFont(new Font("SansSerif", Font.ITALIC, 14));
        lblMissatge.setForeground(new Color(127, 140, 141));
        panel.add(lblMissatge, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * Actualitza el panell de mètriques amb els resultats.
     * Usa Map de mètriques en lloc d'Avaluacio del Domini.
     */
    private void actualitzarPanelMetriques(Map<String, String> metriques, int totalPunts, int numClusters) {
        panelMetriques.removeAll();
        panelMetriques.setLayout(new BorderLayout(10, 10));
        panelMetriques.setBorder(BorderFactory.createTitledBorder("Mètriques de qualitat"));
        panelMetriques.setBackground(Color.WHITE);
        
        // Panel principal compacte amb informació bàsica
        JPanel panelPrincipal = new JPanel(new BorderLayout(10, 10));
        panelPrincipal.setOpaque(false);
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Resum principal amb les 2 mètriques més importants
        JPanel gridMetriques = new JPanel(new GridLayout(1, 2, 15, 0));
        gridMetriques.setOpaque(false);
        
        double silhueta = Double.parseDouble(metriques.get("silhueta"));
        double daviesBouldin = Double.parseDouble(metriques.get("daviesBouldin"));
        
        // Silhueta - Mètrica principal
        gridMetriques.add(crearTarjetaMetricaCompacta(
            "📈 Coeficient Silhueta", 
            silhueta, 
            -1, 1, 
            true,
            new Color(46, 204, 113)
        ));
        
        // Davies-Bouldin - Segona mètrica important
        gridMetriques.add(crearTarjetaMetricaCompacta(
            "📊 Índex Davies-Bouldin", 
            daviesBouldin, 
            0, 3, 
            false,
            new Color(155, 89, 182)
        ));
        
        panelPrincipal.add(gridMetriques, BorderLayout.CENTER);
        
        // Barra inferior amb resum i botó de detalls
        JPanel panelInferior = new JPanel(new BorderLayout(10, 0));
        panelInferior.setBackground(new Color(248, 249, 250));
        panelInferior.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(189, 195, 199)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        // Resum a l'esquerra
        JPanel panelResum = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        panelResum.setOpaque(false);
        
        JLabel lblPunts = new JLabel("🔢 " + totalPunts + " punts");
        lblPunts.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblPunts.setForeground(new Color(52, 73, 94));
        
        JLabel lblClusters = new JLabel("📦 " + numClusters + " clusters");
        lblClusters.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblClusters.setForeground(new Color(52, 73, 94));
        
        String valoracio = obtenirValoracioGeneral(silhueta);
        JLabel lblValoracio = new JLabel("⭐ " + valoracio);
        lblValoracio.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblValoracio.setForeground(obtenirColorValoracioGeneral(silhueta));
        
        panelResum.add(lblPunts);
        panelResum.add(lblClusters);
        panelResum.add(lblValoracio);
        
        // Botó de detalls a la dreta
        JButton btnDetalls = new JButton("🔍 Veure més");
        btnDetalls.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnDetalls.setBackground(new Color(52, 152, 219));
        btnDetalls.setForeground(Color.WHITE);
        btnDetalls.setFocusPainted(false);
        btnDetalls.setBorderPainted(false);
        btnDetalls.setOpaque(true);
        btnDetalls.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDetalls.setPreferredSize(new Dimension(180, 30));
        btnDetalls.addActionListener(e -> mostrarDetallsMetriques(metriques, totalPunts, numClusters));
        
        panelInferior.add(panelResum, BorderLayout.WEST);
        panelInferior.add(btnDetalls, BorderLayout.EAST);
        
        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);
        
        panelMetriques.add(panelPrincipal, BorderLayout.CENTER);
        
        panelMetriques.revalidate();
        panelMetriques.repaint();
    }
    
    /**
     * Crea una targeta compacta per una mètrica.
     */
    private JPanel crearTarjetaMetricaCompacta(String nom, double valor, double min, double max, 
                                                boolean altMillor, Color color) {
        JPanel targeta = new JPanel();
        targeta.setLayout(new BoxLayout(targeta, BoxLayout.Y_AXIS));
        targeta.setBackground(new Color(248, 249, 250));
        targeta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        
        // Nom de la mètrica
        JLabel lblNom = new JLabel(nom);
        lblNom.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblNom.setForeground(new Color(52, 73, 94));
        lblNom.setAlignmentX(Component.CENTER_ALIGNMENT);
        targeta.add(lblNom);
        targeta.add(Box.createVerticalStrut(8));
        
        // Valor numèric gran
        JLabel lblValor = new JLabel(String.format("%.3f", valor));
        lblValor.setFont(new Font("SansSerif", Font.BOLD, 32));
        lblValor.setForeground(color);
        lblValor.setAlignmentX(Component.CENTER_ALIGNMENT);
        targeta.add(lblValor);
        targeta.add(Box.createVerticalStrut(8));
        
        // Indicador de qualitat
        String qualitat = obtenirQualitatMetrica(valor, min, max, altMillor);
        JLabel lblQualitat = new JLabel(qualitat);
        lblQualitat.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblQualitat.setForeground(obtenirColorQualitat(valor, min, max, altMillor));
        lblQualitat.setAlignmentX(Component.CENTER_ALIGNMENT);
        targeta.add(lblQualitat);
        
        return targeta;
    }
    
    /**
     * Mostra un diàleg amb totes les mètriques detallades.
     */
    private void mostrarDetallsMetriques(Map<String, String> metriques, int totalPunts, int numClusters) {
        JDialog dialog = new JDialog(getParentFrame(), "Detalls de les Mètriques", true);
        dialog.setLayout(new BorderLayout(0, 0));
        dialog.setBackground(new Color(236, 240, 241));
        
        // Panel principal amb fons gris
        JPanel panelPrincipal = new JPanel(new BorderLayout(15, 15));
        panelPrincipal.setBackground(new Color(236, 240, 241));
        panelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 20, 15, 20));
        
        // Títol
        JLabel titol = new JLabel("📊 Mètriques Completes de Qualitat del Clustering");
        titol.setFont(new Font("SansSerif", Font.BOLD, 18));
        titol.setForeground(new Color(41, 128, 185));
        panelPrincipal.add(titol, BorderLayout.NORTH);
        
        // Panel amb totes les mètriques
        JPanel gridMetriques = new JPanel(new GridLayout(2, 2, 15, 15));
        gridMetriques.setBackground(new Color(236, 240, 241));
        
        double silhueta = Double.parseDouble(metriques.get("silhueta"));
        double sse = Double.parseDouble(metriques.get("sse"));
        double daviesBouldin = Double.parseDouble(metriques.get("daviesBouldin"));
        double calinskiHarabasz = Double.parseDouble(metriques.get("calinskiHarabasz"));
        
        // Totes les 4 mètriques amb descripció completa
        gridMetriques.add(crearTarjetaMetrica(
            "📈 Coeficient Silhueta", 
            silhueta, 
            -1, 1, 
            "Mesura la cohesió interna dels clusters.\nValors propers a 1 indiquen clusters ben definits.\nValors negatius indiquen mala agrupació.",
            true,
            new Color(46, 204, 113)
        ));
        
        gridMetriques.add(crearTarjetaMetrica(
            "📉 SSE Total", 
            sse, 
            0, 100, 
            "Suma d'errors quadrats (Sum of Squared Errors).\nMesura la compacitat dels clusters.\nValors baixos indiquen clusters més compactes.",
            false,
            new Color(231, 76, 60)
        ));
        
        gridMetriques.add(crearTarjetaMetrica(
            "📊 Índex Davies-Bouldin", 
            daviesBouldin, 
            0, 3, 
            "Mesura la separació entre clusters.\nValors baixos indiquen millor separació.\nÍndex òptim és proper a 0.",
            false,
            new Color(155, 89, 182)
        ));
        
        gridMetriques.add(crearTarjetaMetrica(
            "📊 Índex Calinski-Harabasz", 
            calinskiHarabasz, 
            0, 1000, 
            "Índex de variància entre clusters.\nValors alts indiquen clusters ben definits.\nMillor separació entre grups.",
            true,
            new Color(52, 152, 219)
        ));
        
        panelPrincipal.add(gridMetriques, BorderLayout.CENTER);
        
        // Panel inferior amb resum i botó
        JPanel panelInferior = new JPanel(new BorderLayout(10, 0));
        panelInferior.setBackground(new Color(236, 240, 241));
        panelInferior.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        
        // Resum a l'esquerra
        JPanel panelResum = new JPanel(new FlowLayout(FlowLayout.LEFT, 30, 8));
        panelResum.setBackground(new Color(52, 73, 94));
        panelResum.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        
        JLabel lblPunts = new JLabel("🔢 Total punts: " + totalPunts);
        lblPunts.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblPunts.setForeground(Color.WHITE);
        
        JLabel lblClusters = new JLabel("📦 Clusters: " + numClusters);
        lblClusters.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblClusters.setForeground(Color.WHITE);
        
        String valoracio = obtenirValoracioGeneral(silhueta);
        JLabel lblValoracio = new JLabel("⭐ " + valoracio);
        lblValoracio.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblValoracio.setForeground(new Color(241, 196, 15));
        
        panelResum.add(lblPunts);
        panelResum.add(lblClusters);
        panelResum.add(lblValoracio);
        
        // Botó tancar a la dreta
        JPanel panelBoto = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBoto.setBackground(new Color(236, 240, 241));
        
        JButton btnTancar = new JButton("Tancar");
        btnTancar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnTancar.setBackground(new Color(149, 165, 166));
        btnTancar.setForeground(Color.WHITE);
        btnTancar.setFocusPainted(false);
        btnTancar.setBorderPainted(false);
        btnTancar.setOpaque(true);
        btnTancar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTancar.setPreferredSize(new Dimension(120, 35));
        btnTancar.addActionListener(e -> dialog.dispose());
        panelBoto.add(btnTancar);
        
        panelInferior.add(panelResum, BorderLayout.CENTER);
        panelInferior.add(panelBoto, BorderLayout.EAST);
        
        panelPrincipal.add(panelInferior, BorderLayout.SOUTH);
        
        dialog.add(panelPrincipal, BorderLayout.CENTER);
        
        dialog.pack();
        dialog.setMinimumSize(new Dimension(800, 600));
        dialog.setLocationRelativeTo(getParentFrame());
        dialog.setVisible(true);
    }
    
    /**
     * Obté el color per a la valoració general.
     */
    private Color obtenirColorValoracioGeneral(double silhueta) {
        if (silhueta >= 0.5) return new Color(46, 204, 113);  // Verd
        if (silhueta >= 0.25) return new Color(241, 196, 15);  // Groc
        return new Color(231, 76, 60);  // Vermell
    }
    
    /**
     * Crea una targeta visual per una mètrica.
     */
    private JPanel crearTarjetaMetrica(String nom, double valor, double min, double max, 
                                        String descripcio, boolean altMillor, Color color) {
        JPanel targeta = new JPanel();
        targeta.setLayout(new BoxLayout(targeta, BoxLayout.Y_AXIS));
        targeta.setBackground(Color.WHITE);
        targeta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Nom de la mètrica
        JLabel lblNom = new JLabel(nom);
        lblNom.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblNom.setForeground(new Color(52, 73, 94));
        lblNom.setAlignmentX(Component.LEFT_ALIGNMENT);
        targeta.add(lblNom);
        targeta.add(Box.createVerticalStrut(8));
        
        // Valor numèric gran
        JLabel lblValor = new JLabel(String.format("%.4f", valor));
        lblValor.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblValor.setForeground(color);
        lblValor.setAlignmentX(Component.LEFT_ALIGNMENT);
        targeta.add(lblValor);
        targeta.add(Box.createVerticalStrut(10));
        
        // Barra de progrés visual
        JProgressBar barra = new JProgressBar(0, 100);
        double valorNorm = Math.max(0, Math.min(100, ((valor - min) / (max - min)) * 100));
        barra.setValue((int) valorNorm);
        barra.setStringPainted(false);
        barra.setForeground(color);
        barra.setBackground(new Color(236, 240, 241));
        barra.setPreferredSize(new Dimension(200, 8));
        barra.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));
        barra.setAlignmentX(Component.LEFT_ALIGNMENT);
        targeta.add(barra);
        targeta.add(Box.createVerticalStrut(8));
        
        // Indicador de qualitat
        String qualitat = obtenirQualitatMetrica(valor, min, max, altMillor);
        JLabel lblQualitat = new JLabel(qualitat);
        lblQualitat.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblQualitat.setForeground(obtenirColorQualitat(valor, min, max, altMillor));
        lblQualitat.setAlignmentX(Component.LEFT_ALIGNMENT);
        targeta.add(lblQualitat);
        targeta.add(Box.createVerticalStrut(5));
        
        // Descripció
        JLabel lblDesc = new JLabel("<html><p style='width:150px; color:#7f8c8d; font-size:10px'>" + 
                                    descripcio.replace("\n", "<br>") + "</p></html>");
        lblDesc.setFont(new Font("SansSerif", Font.PLAIN, 10));
        lblDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        targeta.add(lblDesc);
        
        return targeta;
    }
    
    /**
     * Obté una valoració textual de la qualitat d'una mètrica.
     */
    private String obtenirQualitatMetrica(double valor, double min, double max, boolean altMillor) {
        double normalitzat = (valor - min) / (max - min);
        if (!altMillor) normalitzat = 1 - normalitzat;
        
        if (normalitzat >= 0.8) return "✓ Excel·lent";
        if (normalitzat >= 0.6) return "✓ Bo";
        if (normalitzat >= 0.4) return "~ Acceptable";
        if (normalitzat >= 0.2) return "⚠ Millorable";
        return "✗ Deficient";
    }
    
    /**
     * Obté el color per a la valoració de qualitat.
     */
    private Color obtenirColorQualitat(double valor, double min, double max, boolean altMillor) {
        double normalitzat = (valor - min) / (max - min);
        if (!altMillor) normalitzat = 1 - normalitzat;
        
        if (normalitzat >= 0.6) return new Color(46, 204, 113);  // Verd
        if (normalitzat >= 0.4) return new Color(241, 196, 15);  // Groc
        return new Color(231, 76, 60);  // Vermell
    }
    
    /**
     * Obté una valoració general del clustering.
     */
    private String obtenirValoracioGeneral(double silhueta) {
        if (silhueta >= 0.7) return "Clustering Excel·lent";
        if (silhueta >= 0.5) return "Clustering Bo";
        if (silhueta >= 0.25) return "Clustering Acceptable";
        if (silhueta >= 0) return "Clustering Feble";
        return "Clustering Deficient";
    }

    /**
     * Crea una etiqueta estilitzada.
     */
    private JLabel crearLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(new Color(52, 73, 94));
        return label;
    }

    /**
     * Crea un botó estilitzat.
     */
    private JButton crearBoto(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(160, 35));
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            Color colorOriginal = color;
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (btn.isEnabled()) {
                    btn.setBackground(colorOriginal.darker());
                }
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(colorOriginal);
            }
        });
        
        return btn;
    }

    /**
     * Actualitza les dades del panell.
     */
    public void actualitzarDades() {
        actualitzarComboEnquestes();
        actualitzarInfoEnquesta();
    }
    
    /**
     * Mostra un missatge d'error.
     */
    public void mostrarError(String missatge) {
        JOptionPane.showMessageDialog(this, missatge, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    /**
     * Mostra un missatge informatiu.
     */
    public void mostrarInfo(String missatge) {
        JOptionPane.showMessageDialog(this, missatge, "Informació", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Actualitza el combo d'enquestes.
     * Usa {@code List<String[]>} en lloc de {@code List<Enquesta>}.
     */
    private void actualitzarComboEnquestes() {
        comboEnquestes.removeAllItems();
        List<String[]> enquestes = actions.llistarEnquestes();
        for (String[] dades : enquestes) {
            // dades = [id, titol, descripcio, numPreguntes]
            comboEnquestes.addItem(new ComboBoxItem(dades[0], dades[1] + " (" + dades[0] + ")"));
        }
    }

    /**
     * Actualitza la informació de l'enquesta seleccionada.
     * Usa Map en lloc d'Enquesta.
     */
    private void actualitzarInfoEnquesta() {
        ComboBoxItem item = (ComboBoxItem) comboEnquestes.getSelectedItem();
        if (item != null) {
            String idEnquesta = item.getId();
            Map<String, String> dadesEnquesta = actions.obtenirDadesEnquesta(idEnquesta);
            if (dadesEnquesta != null) {
                int numRespostes = actions.llistarRespostes(idEnquesta).size();
                int numPreguntes = Integer.parseInt(dadesEnquesta.get("numPreguntes"));
                labelEstatAnalisi.setText(numRespostes + " respostes, " + numPreguntes + " preguntes");
                
                // Ajustar límit de K segons número de respostes
                if (numRespostes > 0) {
                    ((SpinnerNumberModel) spinnerK.getModel()).setMaximum(numRespostes);
                    if ((int) spinnerK.getValue() > numRespostes) {
                        spinnerK.setValue(Math.min(3, numRespostes));
                    }
                }
                
                btnExecutar.setEnabled(numRespostes >= 1);
                btnSeleccioK.setEnabled(numRespostes >= 3);
            }
        } else {
            labelEstatAnalisi.setText("Selecciona una enquesta per analitzar");
            btnExecutar.setEnabled(false);
            btnSeleccioK.setEnabled(false);
        }
    }

    /**
     * Executa l'algorisme K-means amb els paràmetres configurats.
     * Usa boolean en lloc de Clustering.
     */
    private void executarKmeans() {
        ComboBoxItem item = (ComboBoxItem) comboEnquestes.getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(getParentFrame(),
                "Selecciona una enquesta primer.",
                "Avís",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        String idEnquesta = item.getId();
        int k = (int) spinnerK.getValue();
        int maxIteracions = (int) spinnerMaxIteracions.getValue();
        double tolerancia = (double) spinnerTolerancia.getValue();
        boolean usarKmeansPlusPlus = checkKmeansPlusPlus.isSelected();

        // Validar que K és positiu
        if (k <= 0) {
            JOptionPane.showMessageDialog(getParentFrame(),
                "El nombre de clústers ha de ser positiu (rebut: " + k + ").",
                "Error de configuració",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validar que hi ha prou respostes
        int numRespostes = actions.llistarRespostes(idEnquesta).size();
        if (numRespostes < k) {
            JOptionPane.showMessageDialog(getParentFrame(),
                "El nombre de clusters (K=" + k + ") no pot ser major que el nombre de respostes (" + numRespostes + ").",
                "Error de configuració",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Executar en un thread separat amb diàleg de progrés
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return actions.executarKmeans(idEnquesta, k, maxIteracions, tolerancia, usarKmeansPlusPlus);
            }

            @Override
            protected void done() {
                try {
                    boolean exit = get();
                    if (exit) {
                        mostrarResultats();
                        btnExportar.setEnabled(true);
                    } else {
                        JOptionPane.showMessageDialog(getParentFrame(),
                            "No s'ha pogut executar l'algorisme K-means.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(getParentFrame(),
                        "Error en executar K-means: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        mostrarMetriquesCarregant();
        worker.execute();
        setCursor(Cursor.getDefaultCursor());
    }
    
    /**
     * Mostra un missatge de càrrega al panell de mètriques.
     */
    private void mostrarMetriquesCarregant() {
        panelMetriques.removeAll();
        panelMetriques.setLayout(new BorderLayout());
        
        JLabel lblCarregant = new JLabel("⏳ Executant algorisme K-means...", SwingConstants.CENTER);
        lblCarregant.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblCarregant.setForeground(new Color(52, 152, 219));
        panelMetriques.add(lblCarregant, BorderLayout.CENTER);
        
        panelMetriques.revalidate();
        panelMetriques.repaint();
    }

    /**
     * Mostra els resultats del clustering.
     * Usa mètodes de CtrlPresentacio en lloc d'objectes Domini.
     */
    private void mostrarResultats() {
        if (!actions.hiHaClusteringActiu()) return;

        // Netejar taula
        modelTaulaClusters.setRowCount(0);

        // Afegir clusters a la taula
        // obtenirDadesClusters() retorna [idCluster, numElements, sseCluster]
        List<String[]> dadesClusters = actions.obtenirDadesClusters();
        for (String[] cluster : dadesClusters) {
            int clusterId = Integer.parseInt(cluster[0]);
            int numElements = Integer.parseInt(cluster[1]);
            double sseCluster = Double.parseDouble(cluster[2]);
            Object[] fila = {
                "Cluster " + (clusterId + 1),
                numElements,
                String.format("%.4f", sseCluster)
            };
            modelTaulaClusters.addRow(fila);
        }

        // Mostrar mètriques amb el nou disseny visual
        Map<String, String> metriques = actions.obtenirMetriquesAvaluacio();
        if (metriques != null) {
            int totalPunts = actions.obtenirTotalPuntsClustering();
            int numClusters = actions.obtenirNumClusters();
            actualitzarPanelMetriques(metriques, totalPunts, numClusters);
        }
    }

    /**
     * Mostra els membres del cluster seleccionat.
     * Usa mètodes de CtrlPresentacio en lloc d'objectes Domini.
     */
    private void mostrarMembresCluster() {
        int fila = taulaClusters.getSelectedRow();
        if (fila == -1 || !actions.hiHaClusteringActiu()) return;

        // Obtenir IDs de les respostes en aquest cluster
        List<String> idsRespostes = actions.obtenirRespostesCluster(fila);

        StringBuilder sb = new StringBuilder();
        sb.append("Membres del Cluster ").append(fila + 1).append(":\n");
        sb.append("─────────────────────────────────\n");
        for (String idResposta : idsRespostes) {
            sb.append("  • ").append(idResposta).append("\n");
        }
        
        if (idsRespostes.isEmpty()) {
            sb.append("  (Cap membre en aquest cluster)\n");
        }

        // Crear un JTextArea amb scroll per mostrar molts membres
        JTextArea textArea = new JTextArea(sb.toString());
        textArea.setEditable(false);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        textArea.setCaretPosition(0);
        
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(400, 300));
        
        JOptionPane.showMessageDialog(getParentFrame(),
            scrollPane,
            "Membres del Cluster " + (fila + 1) + " (" + idsRespostes.size() + " membres)",
            JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Obre el diàleg per seleccionar K automàticament.
     */
    private void seleccionarKAutomaticament() {
        ComboBoxItem item = (ComboBoxItem) comboEnquestes.getSelectedItem();
        if (item == null) {
            JOptionPane.showMessageDialog(getParentFrame(),
                "Selecciona una enquesta primer.",
                "Avís",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        DialogSeleccioK dialog = new DialogSeleccioK(getParentFrame(), item.getId(), actions);
        dialog.setVisible(true);
        
        if (dialog.getKSeleccionat() > 0) {
            spinnerK.setValue(dialog.getKSeleccionat());
            JOptionPane.showMessageDialog(getParentFrame(),
                "K òptim seleccionat: " + dialog.getKSeleccionat(),
                "Selecció de K",
                JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * Exporta els resultats del clustering a CSV.
     * Usa mètodes de CtrlPresentacio en lloc de paràmetres Domini.
     */
    private void exportarResultats() {
        if (!actions.hiHaClusteringActiu()) {
            JOptionPane.showMessageDialog(getParentFrame(),
                "No hi ha resultats per exportar. Executa primer l'algorisme K-means.",
                "Avís",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Desa els resultats del clustering");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fitxers CSV", "csv"));
        fileChooser.setSelectedFile(new File("clustering_resultats.csv"));

        // Directori inicial
        File dirInicial = new File(System.getProperty("user.dir") + "/../EXE");
        if (dirInicial.exists()) {
            fileChooser.setCurrentDirectory(dirInicial);
        }

        int resultat = fileChooser.showSaveDialog(getParentFrame());
        if (resultat == JFileChooser.APPROVE_OPTION) {
            File fitxer = fileChooser.getSelectedFile();
            if (!fitxer.getName().endsWith(".csv")) {
                fitxer = new File(fitxer.getAbsolutePath() + ".csv");
            }
            try {
                actions.exportarClustersCsv(fitxer.toPath());
                JOptionPane.showMessageDialog(getParentFrame(),
                    "Resultats exportats correctament a:\n" + fitxer.getName(),
                    "Exportació completada",
                    JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(getParentFrame(),
                    "Error en exportar els resultats:\n" + e.getMessage(),
                    "Error d'exportació",
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
