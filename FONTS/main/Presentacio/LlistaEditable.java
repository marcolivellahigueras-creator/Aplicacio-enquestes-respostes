package Presentacio;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Component reutilitzable per gestionar llistes editables (afegir, editar, eliminar).
 * 
 * Usat per:
 * - Opcions de preguntes de selecció
 * - Qualsevol llista editable
 * 
 * Característiques:
 * - Botons per afegir, editar, eliminar, moure
 * - Estil visual consistent
 * - Notificació de canvis
 */
public class LlistaEditable extends JPanel {
    
    private final DefaultListModel<String> model;
    private final JList<String> llista;
    private final JTextField campNouElement;
    
    /** Acció a executar quan canvia la llista */
    private Runnable onCanvi;
    
    /**
     * Crea una llista editable amb títol.
     */
    public LlistaEditable(String titol) {
        this(titol, true);
    }
    
    /**
     * Crea una llista editable.
     * @param titol títol del panell
     * @param mostrarMoviment si true, mostra botons per moure elements
     */
    public LlistaEditable(String titol, boolean mostrarMoviment) {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createTitledBorder(titol));
        
        model = new DefaultListModel<>();
        llista = new JList<>(model);
        llista.setFont(ComponentsVisuals.FONT_NORMAL);
        llista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Panell superior per afegir nous elements
        JPanel panelAfegir = new JPanel(new BorderLayout(5, 0));
        campNouElement = new JTextField();
        campNouElement.setFont(ComponentsVisuals.FONT_NORMAL);
        campNouElement.addActionListener(e -> afegirElement());
        
        JButton btnAfegir = crearBotoIcona("+", ComponentsVisuals.COLOR_EXIT, "Afegir element");
        btnAfegir.addActionListener(e -> afegirElement());
        
        panelAfegir.add(campNouElement, BorderLayout.CENTER);
        panelAfegir.add(btnAfegir, BorderLayout.EAST);
        
        add(panelAfegir, BorderLayout.NORTH);
        
        // Llista central
        JScrollPane scroll = new JScrollPane(llista);
        scroll.setPreferredSize(new Dimension(200, 150));
        add(scroll, BorderLayout.CENTER);
        
        JPanel panelBotons = new JPanel();
        panelBotons.setLayout(new BoxLayout(panelBotons, BoxLayout.Y_AXIS));
        // Amplada mínima per evitar retallament de text en sistemes macOS
        panelBotons.setPreferredSize(new Dimension(40, 10));
    panelBotons.setMinimumSize(new Dimension(40, 10));
    panelBotons.setMaximumSize(new Dimension(40, Integer.MAX_VALUE));
        
        JButton btnEditar = crearBotoIcona("✎", ComponentsVisuals.COLOR_PRIMARI, "Editar seleccionat");
        btnEditar.addActionListener(e -> editarElement());
        
        JButton btnEliminar = crearBotoIcona("✕", ComponentsVisuals.COLOR_PERILL, "Eliminar seleccionat");
        btnEliminar.addActionListener(e -> eliminarElement());
        
        panelBotons.add(btnEditar);
        panelBotons.add(Box.createVerticalStrut(5));
        panelBotons.add(btnEliminar);
        
        if (mostrarMoviment) {
            panelBotons.add(Box.createVerticalStrut(10));
            
            JButton btnPujar = crearBotoIcona("▲", ComponentsVisuals.COLOR_ESPECIAL, "Moure amunt");
            btnPujar.addActionListener(e -> moureElement(-1));
            
            JButton btnBaixar = crearBotoIcona("▼", ComponentsVisuals.COLOR_ESPECIAL, "Moure avall");
            btnBaixar.addActionListener(e -> moureElement(1));
            
            panelBotons.add(btnPujar);
            panelBotons.add(Box.createVerticalStrut(5));
            panelBotons.add(btnBaixar);
        }
        
        add(panelBotons, BorderLayout.EAST);
    }
    
    /**
     * Crea un botó petit amb icona per a la llista editable.
     */
    private JButton crearBotoIcona(String text, Color color, String tooltip) {
        JButton boto = new JButton();
        boto.setIcon(crearIcona(text, 14, Color.WHITE));
        boto.setBackground(color);
        boto.setForeground(Color.WHITE);
        boto.setFocusPainted(false);
        boto.setBorderPainted(false);
        boto.setOpaque(true);
        boto.setToolTipText(tooltip);
        boto.setCursor(new Cursor(Cursor.HAND_CURSOR));
        Dimension mida = new Dimension(40, 26);
        boto.setPreferredSize(mida);
        boto.setMinimumSize(mida);
        boto.setMaximumSize(mida);
        boto.setHorizontalAlignment(SwingConstants.CENTER);
        boto.setVerticalAlignment(SwingConstants.CENTER);
        boto.setMargin(new Insets(0, 0, 0, 0));
        return boto;
    }

    /**
     * Crea una icona simple (pintada) per evitar problemes de fonts/ellipsis ("...") a macOS.
     */
    private Icon crearIcona(String tipus, int size, Color color) {
        return new Icon() {
            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }

            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(color);
                    g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                    int cx = x + size / 2;
                    int cy = y + size / 2;
                    int r = Math.max(3, size / 3);

                    switch (tipus) {
                        case "+":
                            g2.drawLine(cx - r, cy, cx + r, cy);
                            g2.drawLine(cx, cy - r, cx, cy + r);
                            break;
                        case "✕":
                            g2.drawLine(cx - r, cy - r, cx + r, cy + r);
                            g2.drawLine(cx + r, cy - r, cx - r, cy + r);
                            break;
                        case "▲": {
                            Path2D p = new Path2D.Float();
                            p.moveTo(cx, cy - r);
                            p.lineTo(cx - r, cy + r);
                            p.lineTo(cx + r, cy + r);
                            p.closePath();
                            g2.fill(p);
                            break;
                        }
                        case "▼": {
                            Path2D p = new Path2D.Float();
                            p.moveTo(cx - r, cy - r);
                            p.lineTo(cx + r, cy - r);
                            p.lineTo(cx, cy + r);
                            p.closePath();
                            g2.fill(p);
                            break;
                        }
                        case "✎":
                        default:
                            // Llapis simple: línia diagonal + punta
                            g2.drawLine(cx - r, cy + r, cx + r, cy - r);
                            g2.drawLine(cx + r - 3, cy - r + 3, cx + r, cy - r);
                            break;
                    }
                } finally {
                    g2.dispose();
                }
            }
        };
    }

    /**
     * Afegeix un element a la llista.
     */
    private void afegirElement() {
        String text = campNouElement.getText().trim();
        if (!text.isEmpty()) {
            if (model.contains(text)) {
                ComponentsVisuals.mostrarAvis(this, "Aquest element ja existeix a la llista.");
                return;
            }
            model.addElement(text);
            campNouElement.setText("");
            campNouElement.requestFocus();
            notificarCanvi();
        }
    }
    
    /**
     * Edita l'element seleccionat.
     */
    private void editarElement() {
        int index = llista.getSelectedIndex();
        if (index < 0) {
            ComponentsVisuals.mostrarAvis(this, "Selecciona un element per editar.");
            return;
        }
        
        String valorActual = model.get(index);
        String nouValor = JOptionPane.showInputDialog(this, "Editar element:", valorActual);
        
        if (nouValor != null && !nouValor.trim().isEmpty()) {
            model.set(index, nouValor.trim());
            notificarCanvi();
        }
    }
    
    /**
     * Elimina l'element seleccionat.
     */
    private void eliminarElement() {
        int index = llista.getSelectedIndex();
        if (index < 0) {
            ComponentsVisuals.mostrarAvis(this, "Selecciona un element per eliminar.");
            return;
        }
        
        model.remove(index);
        notificarCanvi();
    }
    
    /**
     * Mou l'element seleccionat.
     * @param direccio -1 per pujar, +1 per baixar
     */
    private void moureElement(int direccio) {
        int index = llista.getSelectedIndex();
        if (index < 0) return;
        
        int nouIndex = index + direccio;
        if (nouIndex < 0 || nouIndex >= model.size()) return;
        
        String element = model.remove(index);
        model.add(nouIndex, element);
        llista.setSelectedIndex(nouIndex);
        notificarCanvi();
    }
    
    /**
     * Notifica que la llista ha canviat.
     */
    private void notificarCanvi() {
        if (onCanvi != null) {
            onCanvi.run();
        }
    }
    
    // ==================== API PÚBLICA ====================
    
    /**
     * Estableix l'acció a executar quan canvia la llista.
     */
    public void setOnCanvi(Runnable accio) {
        this.onCanvi = accio;
    }
    
    /**
     * Retorna els elements de la llista.
     */
    public List<String> getElements() {
        List<String> elements = new ArrayList<>();
        for (int i = 0; i < model.size(); i++) {
            elements.add(model.get(i));
        }
        return elements;
    }
    
    /**
     * Estableix els elements de la llista.
     */
    public void setElements(List<String> elements) {
        model.clear();
        for (String element : elements) {
            model.addElement(element);
        }
    }
    
    /**
     * Afegeix un element a la llista.
     */
    public void afegir(String element) {
        if (!model.contains(element)) {
            model.addElement(element);
        }
    }
    
    /**
     * Neteja la llista.
     */
    public void netejar() {
        model.clear();
    }
    
    /**
     * Retorna el nombre d'elements.
     */
    public int getNumElements() {
        return model.size();
    }
    
    /**
     * Indica si la llista està buida.
     */
    public boolean isEmpty() {
        return model.isEmpty();
    }
}
