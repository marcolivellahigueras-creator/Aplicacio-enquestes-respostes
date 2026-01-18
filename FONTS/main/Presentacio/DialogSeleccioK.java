package Presentacio;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Diàleg per seleccionar automàticament el valor òptim de K
 * utilitzant el mètode del colze (Elbow method).
 * 
 * DESACOBLAT: Rep AnalisiActions per injecció, no depèn de CtrlPresentacio.
 */
public class DialogSeleccioK extends JDialog {
    private final AnalisiActions actions;
    private final String idEnquesta;
    
    private JSpinner spinnerKMin;
    private JSpinner spinnerKMax;
    private JSpinner spinnerMaxIteracions;
    private JSpinner spinnerTolerancia;
    private JCheckBox checkKmeansPlusPlus;
    private JButton btnCalcular;
    private JTextArea areaResultats;
    private JPanel panelGrafic;
    
    private int kSeleccionat = -1;
    
    // Dades de la selecció (tipus bàsics en lloc de SeleccioK)
    private List<Integer> valorsK;
    private List<Double> valorsSse;

    /**
     * Construeix el diàleg de selecció de K.
     * @param parent finestra pare
     * @param idEnquesta ID de l'enquesta
     * @param actions interfície d'accions d'anàlisi
     */
    public DialogSeleccioK(Frame parent, String idEnquesta, AnalisiActions actions) {
        super(parent, "Selecció Automàtica de K (Mètode del Colze)", true);
        this.actions = actions;
        this.idEnquesta = idEnquesta;
        this.valorsK = new ArrayList<>();
        this.valorsSse = new ArrayList<>();
        inicialitzarComponents();
        pack();
        setMinimumSize(new Dimension(700, 550));
        setLocationRelativeTo(parent);
    }

    /**
     * Inicialitza els components del diàleg.
     */
    private void inicialitzarComponents() {
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Títol
        JLabel titolDialog = new JLabel("🔍 Mètode del Colze - Selecció Automàtica de K");
        titolDialog.setFont(new Font("SansSerif", Font.BOLD, 18));
        titolDialog.setForeground(new Color(41, 128, 185));
        add(titolDialog, BorderLayout.NORTH);

        // Panel central dividit
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(250);
        splitPane.setResizeWeight(0.35);

        // Panel de configuració
        JPanel panelConfig = crearPanelConfiguracio();
        splitPane.setLeftComponent(panelConfig);

        // Panel de resultats
        JPanel panelResultats = crearPanelResultats();
        splitPane.setRightComponent(panelResultats);

        add(splitPane, BorderLayout.CENTER);

        // Botons inferiors
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        
        JButton btnAcceptar = crearBoto("Acceptar K", new Color(46, 204, 113));
        btnAcceptar.addActionListener(e -> acceptarSeleccio());
        
        JButton btnCancelar = crearBoto("Cancel·lar", new Color(149, 165, 166));
        btnCancelar.addActionListener(e -> dispose());

        buttonPanel.add(btnCancelar);
        buttonPanel.add(btnAcceptar);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Crea el panell de configuració.
     */
    private JPanel crearPanelConfiguracio() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Paràmetres"));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        // K mínim
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(crearLabel("K mínim:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.weightx = 1.0;
        spinnerKMin = new JSpinner(new SpinnerNumberModel(2, 2, 20, 1));
        formPanel.add(spinnerKMin, gbc);

        // K màxim
        gbc.gridx = 0; gbc.gridy = row;
        gbc.weightx = 0;
        formPanel.add(crearLabel("K màxim:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.weightx = 1.0;
        spinnerKMax = new JSpinner(new SpinnerNumberModel(10, 3, 50, 1));
        formPanel.add(spinnerKMax, gbc);

        // Màxim iteracions
        gbc.gridx = 0; gbc.gridy = row;
        gbc.weightx = 0;
        formPanel.add(crearLabel("Màx. iteracions:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.weightx = 1.0;
        spinnerMaxIteracions = new JSpinner(new SpinnerNumberModel(100, 10, null, 10));
        formPanel.add(spinnerMaxIteracions, gbc);

        // Tolerància
        gbc.gridx = 0; gbc.gridy = row;
        gbc.weightx = 0;
        formPanel.add(crearLabel("Tolerància:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.weightx = 1.0;
        spinnerTolerancia = new JSpinner(new SpinnerNumberModel(0.001, 0.0001, 1.0, 0.001));
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(spinnerTolerancia, "0.0000");
        spinnerTolerancia.setEditor(editor);
        formPanel.add(spinnerTolerancia, gbc);

        // K-means++
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        checkKmeansPlusPlus = new JCheckBox("Utilitzar K-means++");
        checkKmeansPlusPlus.setSelected(true);
        formPanel.add(checkKmeansPlusPlus, gbc);
        row++;

        panel.add(formPanel, BorderLayout.NORTH);

        // Botó de calcular
        btnCalcular = crearBoto("▶️ Calcular", new Color(52, 152, 219));
        btnCalcular.addActionListener(e -> calcularSeleccioK());
        
        JPanel panelBoto = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelBoto.add(btnCalcular);
        panel.add(panelBoto, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Crea el panell de resultats.
     */
    private JPanel crearPanelResultats() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Resultats"));

        // Gràfic principal més gran
        panelGrafic = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                dibuixarGrafic(g);
            }
        };
        panelGrafic.setBackground(Color.WHITE);
        panelGrafic.setPreferredSize(new Dimension(450, 320));
        panelGrafic.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        panel.add(panelGrafic, BorderLayout.CENTER);

        // Panel inferior amb resum compacte
        areaResultats = new JTextArea(4, 30);
        areaResultats.setFont(new Font("SansSerif", Font.BOLD, 13));
        areaResultats.setEditable(false);
        areaResultats.setBackground(new Color(248, 249, 250));
        areaResultats.setText("  Configura els paràmetres i clica 'Calcular'\n  per trobar el K òptim.");
        areaResultats.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        panel.add(areaResultats, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * Dibuixa el gràfic del mètode del colze.
     */
    private void dibuixarGrafic(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        int width = panelGrafic.getWidth();
        int height = panelGrafic.getHeight();
        int margin = 60;
        int topMargin = 40;

        // Fons gradient
        GradientPaint gradient = new GradientPaint(0, 0, new Color(248, 249, 250), 
                                                   0, height, Color.WHITE);
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, width, height);

        if (valorsK.isEmpty()) {
            g2d.setColor(new Color(149, 165, 166));
            g2d.setFont(new Font("SansSerif", Font.ITALIC, 16));
            String msg = "📊 Executa el càlcul per veure el gràfic del colze";
            FontMetrics fm = g2d.getFontMetrics();
            int msgWidth = fm.stringWidth(msg);
            g2d.drawString(msg, (width - msgWidth) / 2, height / 2);
            return;
        }

        // Trobar rang
        int kMinVal = valorsK.stream().min(Integer::compare).orElse(2);
        int kMaxVal = valorsK.stream().max(Integer::compare).orElse(10);
        double sseMinVal = valorsSse.stream().min(Double::compare).orElse(0.0);
        double sseMaxVal = valorsSse.stream().max(Double::compare).orElse(1.0);
        
        // Afegir marge al rang SSE per visualització
        double rangSSE = sseMaxVal - sseMinVal;
        sseMaxVal += rangSSE * 0.1;
        sseMinVal = Math.max(0, sseMinVal - rangSSE * 0.05);

        int graphWidth = width - margin - 30;
        int graphHeight = height - topMargin - margin;

        // Títol del gràfic
        g2d.setColor(new Color(44, 62, 80));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 16));
        String titol = "📉 Mètode del Colze (Elbow Method)";
        FontMetrics fmTitol = g2d.getFontMetrics();
        g2d.drawString(titol, (width - fmTitol.stringWidth(titol)) / 2, 25);

        // Eixos amb estil
        g2d.setColor(new Color(52, 73, 94));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(margin, height - margin, width - 30, height - margin); // X
        g2d.drawLine(margin, topMargin, margin, height - margin); // Y
        
        // Fletxes als eixos
        int[] xArrow = {width - 30, width - 40, width - 40};
        int[] yArrow = {height - margin, height - margin - 5, height - margin + 5};
        g2d.fillPolygon(xArrow, yArrow, 3);
        
        int[] xArrowY = {margin, margin - 5, margin + 5};
        int[] yArrowY = {topMargin, topMargin + 10, topMargin + 10};
        g2d.fillPolygon(xArrowY, yArrowY, 3);

        // Etiquetes dels eixos
        g2d.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2d.drawString("Nombre de Clusters (K)", width / 2 - 70, height - 10);
        
        g2d.rotate(-Math.PI / 2);
        g2d.drawString("SSE (Suma d'Errors Quadrats)", -height / 2 - 100, 15);
        g2d.rotate(Math.PI / 2);

        // Graella de fons
        g2d.setColor(new Color(236, 240, 241));
        g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 
                                      0, new float[]{5}, 0));
        for (int i = 0; i <= 5; i++) {
            int y = topMargin + (graphHeight * i / 5);
            g2d.drawLine(margin, y, width - 30, y);
        }

        // Valors de l'eix Y (SSE)
        g2d.setColor(new Color(52, 73, 94));
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2d.setStroke(new BasicStroke(1));
        for (int i = 0; i <= 5; i++) {
            int y = height - margin - (graphHeight * i / 5);
            double sseVal = sseMinVal + (sseMaxVal - sseMinVal) * i / 5;
            String label = String.format("%.1f", sseVal);
            FontMetrics fm = g2d.getFontMetrics();
            g2d.drawString(label, margin - fm.stringWidth(label) - 8, y + 5);
        }

        // Dibuixar la corba amb ombra
        g2d.setColor(new Color(52, 152, 219, 50));
        g2d.setStroke(new BasicStroke(4));
        int prevX = -1, prevY = -1;
        for (int i = 0; i < valorsK.size(); i++) {
            int k = valorsK.get(i);
            double sse = valorsSse.get(i);
            
            int x = margin + (int) ((k - kMinVal) / (double) Math.max(1, kMaxVal - kMinVal) * graphWidth);
            int y = height - margin - (int) ((sse - sseMinVal) / Math.max(0.001, sseMaxVal - sseMinVal) * graphHeight);

            if (prevX >= 0) {
                g2d.drawLine(prevX + 2, prevY + 2, x + 2, y + 2); // Ombra
            }
            prevX = x;
            prevY = y;
        }

        // Dibuixar la corba principal
        g2d.setColor(new Color(52, 152, 219));
        g2d.setStroke(new BasicStroke(3));
        prevX = -1;
        prevY = -1;
        for (int i = 0; i < valorsK.size(); i++) {
            int k = valorsK.get(i);
            double sse = valorsSse.get(i);
            
            int x = margin + (int) ((k - kMinVal) / (double) Math.max(1, kMaxVal - kMinVal) * graphWidth);
            int y = height - margin - (int) ((sse - sseMinVal) / Math.max(0.001, sseMaxVal - sseMinVal) * graphHeight);

            if (prevX >= 0) {
                g2d.drawLine(prevX, prevY, x, y);
            }
            prevX = x;
            prevY = y;
        }

        // Dibuixar punts i marques
        for (int i = 0; i < valorsK.size(); i++) {
            int k = valorsK.get(i);
            double sse = valorsSse.get(i);
            
            int x = margin + (int) ((k - kMinVal) / (double) Math.max(1, kMaxVal - kMinVal) * graphWidth);
            int y = height - margin - (int) ((sse - sseMinVal) / Math.max(0.001, sseMaxVal - sseMinVal) * graphHeight);

            // Punt òptim destacat
            if (k == kSeleccionat) {
                // Halo al voltant del punt òptim
                g2d.setColor(new Color(46, 204, 113, 50));
                g2d.fillOval(x - 15, y - 15, 30, 30);
                
                // Punt òptim gran
                g2d.setColor(new Color(46, 204, 113));
                g2d.fillOval(x - 8, y - 8, 16, 16);
                g2d.setColor(Color.WHITE);
                g2d.fillOval(x - 5, y - 5, 10, 10);
                g2d.setColor(new Color(46, 204, 113));
                g2d.fillOval(x - 3, y - 3, 6, 6);
                
                // Etiqueta destacada
                g2d.setFont(new Font("SansSerif", Font.BOLD, 13));
                g2d.setColor(Color.WHITE);
                String label = "★ K=" + k + " (ÒPTIM)";
                FontMetrics fm = g2d.getFontMetrics();
                int labelWidth = fm.stringWidth(label);
                int labelHeight = fm.getHeight();
                
                // Fons de l'etiqueta
                g2d.setColor(new Color(46, 204, 113));
                g2d.fillRoundRect(x - labelWidth/2 - 8, y - 35, labelWidth + 16, labelHeight + 4, 8, 8);
                
                // Text
                g2d.setColor(Color.WHITE);
                g2d.drawString(label, x - labelWidth/2, y - 20);
                
                // Línia apuntant al punt
                g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 
                                              0, new float[]{4, 4}, 0));
                g2d.setColor(new Color(46, 204, 113));
                g2d.drawLine(x, y - 15, x, y - 8);
            } else {
                // Punts normals
                g2d.setColor(new Color(52, 152, 219));
                g2d.fillOval(x - 5, y - 5, 10, 10);
                g2d.setColor(Color.WHITE);
                g2d.fillOval(x - 3, y - 3, 6, 6);
            }

            // Etiqueta K a l'eix X
            g2d.setColor(new Color(52, 73, 94));
            g2d.setFont(new Font("SansSerif", Font.BOLD, 11));
            g2d.drawString(String.valueOf(k), x - 4, height - margin + 18);
            
            // Marques a l'eix X
            g2d.drawLine(x, height - margin, x, height - margin + 5);
        }
    }

    /**
     * Crea una etiqueta estilitzada.
     */
    private JLabel crearLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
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
        btn.setPreferredSize(new Dimension(130, 35));
        return btn;
    }

    /**
     * Executa el càlcul de selecció de K.
     * Usa boolean en lloc de SeleccioK.
     */
    private void calcularSeleccioK() {
        int kMin = (int) spinnerKMin.getValue();
        int kMax = (int) spinnerKMax.getValue();
        int maxIteracions = (int) spinnerMaxIteracions.getValue();
        double tolerancia = (double) spinnerTolerancia.getValue();
        boolean kMeansPlusPlus = checkKmeansPlusPlus.isSelected();

        if (kMin >= kMax) {
            JOptionPane.showMessageDialog(this,
                "El K mínim ha de ser menor que el K màxim.",
                "Error de configuració",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validar que hi ha prou respostes
        int numRespostes = actions.llistarRespostes(idEnquesta).size();
        if (numRespostes < kMax) {
            kMax = numRespostes;
            spinnerKMax.setValue(kMax);
        }

        final int finalKMax = kMax;
        
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        areaResultats.setText("Calculant... Això pot trigar uns segons.");
        
        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return actions.seleccionarKElbow(idEnquesta, kMin, finalKMax, 
                    maxIteracions, tolerancia, kMeansPlusPlus);
            }

            @Override
            protected void done() {
                try {
                    boolean exit = get();
                    if (exit) {
                        carregarResultats();
                        mostrarResultats();
                    } else {
                        JOptionPane.showMessageDialog(DialogSeleccioK.this,
                            "No s'ha pogut completar el càlcul.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(DialogSeleccioK.this,
                        "Error en el càlcul: " + e.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }
                setCursor(Cursor.getDefaultCursor());
            }
        };
        worker.execute();
    }

    /**
     * Carrega els resultats des de CtrlPresentacio.
     * Converteix les dades del Map a llistes de tipus bàsics.
     */
    private void carregarResultats() {
        Map<String, String> dades = actions.obtenirDadesSeleccioK();
        if (dades == null) return;
        
        kSeleccionat = Integer.parseInt(dades.get("millorK"));
        
        // Parsejar les llistes de valors
        valorsK = new ArrayList<>();
        valorsSse = new ArrayList<>();
        
        String[] kParts = dades.get("valorsK").split("\\|");
        String[] sseParts = dades.get("valorsSse").split("\\|");
        
        for (String k : kParts) {
            if (!k.isEmpty()) {
                valorsK.add(Integer.parseInt(k));
            }
        }
        for (String sse : sseParts) {
            if (!sse.isEmpty()) {
                valorsSse.add(Double.parseDouble(sse));
            }
        }
    }

    /**
     * Mostra els resultats del càlcul.
     */
    private void mostrarResultats() {
        if (valorsK.isEmpty()) return;
        
        StringBuilder sb = new StringBuilder();
        sb.append("  ✅ K ÒPTIM RECOMANAT: ").append(kSeleccionat).append("\n\n");
        
        // Trobar la millor reducció (el "colze")
        double maxReduction = 0;
        int indexKSeleccionat = valorsK.indexOf(kSeleccionat);
        if (indexKSeleccionat >= 0 && indexKSeleccionat < valorsSse.size() - 1) {
            maxReduction = valorsSse.get(indexKSeleccionat) - valorsSse.get(indexKSeleccionat + 1);
        }
        
        sb.append("  📊 SSE en K=").append(kSeleccionat).append(": ")
          .append(String.format("%.2f", valorsSse.get(indexKSeleccionat))).append("\n");
        
        if (!valorsSse.isEmpty() && valorsSse.get(0) > 0) {
            sb.append("  📉 Reducció esperada: ").append(String.format("%.2f%%", 
                (maxReduction / valorsSse.get(0)) * 100));
        }
        
        areaResultats.setText(sb.toString());
        areaResultats.setForeground(new Color(46, 204, 113));
        panelGrafic.repaint();
    }

    /**
     * Accepta el K seleccionat i tanca el diàleg.
     */
    private void acceptarSeleccio() {
        if (kSeleccionat <= 0) {
            JOptionPane.showMessageDialog(this,
                "Primer has de calcular el K òptim.",
                "Avís",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        dispose();
    }

    /**
     * Obté el K seleccionat.
     */
    public int getKSeleccionat() {
        return kSeleccionat;
    }
}
