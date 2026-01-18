package Presentacio;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;

/**
 * Component de taula reutilitzable amb funcionalitats comunes.
 * 
 * PATRÓ COMPOSITE: Encapsula una JTable amb totes les funcionalitats comunes
 * (ordenació, cerca, selecció) en un sol component reutilitzable.
 * 
 * Avantatges:
 * - Evita duplicació de codi de taules en tots els panells
 * - Funcionalitats de cerca i ordenació integrades
 * - API simplificada per afegir i obtenir dades
 * - Estil visual consistent
 * 
 * @param <T> Tipus d'objecte que representa cada fila (per referència futura)
 */
public class TaulaBase<T> extends JPanel {
    
    private final JTable taula;
    private final DefaultTableModel model;
    private final TableRowSorter<DefaultTableModel> sorter;
    private JTextField campCerca;
    private int columnesCerca = -1; // -1 = totes
    
    /**
     * Crea una taula amb les columnes especificades.
     */
    public TaulaBase(String[] columnes) {
        this(columnes, false);
    }
    
    /**
     * Crea una taula amb les columnes especificades.
     * @param editable indica si les cel·les són editables
     */
    public TaulaBase(String[] columnes, boolean editable) {
        setLayout(new BorderLayout(5, 5));
        setOpaque(false);
        
        // Model de taula no editable per defecte
        model = new DefaultTableModel(columnes, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return editable;
            }
        };
        
        // Taula amb estil
        taula = new JTable(model);
        configurarEstilTaula();
        
        // Sorter per ordenació
        sorter = new TableRowSorter<>(model);
        taula.setRowSorter(sorter);
        
        // Scroll
        JScrollPane scrollPane = new JScrollPane(taula);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        add(scrollPane, BorderLayout.CENTER);
    }
    
    /**
     * Configura l'estil visual de la taula.
     */
    private void configurarEstilTaula() {
        taula.setFont(ComponentsVisuals.FONT_NORMAL);
        taula.setRowHeight(28);
        taula.setShowGrid(true);
        taula.setGridColor(new Color(230, 230, 230));
        taula.setSelectionBackground(new Color(232, 245, 253));
        taula.setSelectionForeground(Color.BLACK);
        taula.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taula.getTableHeader().setFont(ComponentsVisuals.FONT_SUBTITOL);
        taula.getTableHeader().setBackground(new Color(245, 245, 245));
        taula.getTableHeader().setReorderingAllowed(false);
    }
    
    /**
     * Afegeix un camp de cerca a la part superior.
     */
    public void afegirCerca() {
        afegirCerca(-1); // Cerca en totes les columnes
    }
    
    /**
     * Afegeix un camp de cerca per a columnes específiques.
     * @param columna índex de la columna a cercar, -1 per totes
     */
    public void afegirCerca(int columna) {
        this.columnesCerca = columna;
        
        JPanel panelCerca = new JPanel(new BorderLayout(5, 5));
        panelCerca.setOpaque(false);
        panelCerca.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        JLabel labelCerca = new JLabel("🔍 Cerca:");
        labelCerca.setFont(ComponentsVisuals.FONT_NORMAL);
        
        campCerca = new JTextField(20);
        campCerca.setFont(ComponentsVisuals.FONT_NORMAL);
        campCerca.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { filtrar(); }
            @Override
            public void removeUpdate(DocumentEvent e) { filtrar(); }
            @Override
            public void changedUpdate(DocumentEvent e) { filtrar(); }
        });
        
        JButton btnNetejar = new JButton("✕");
        btnNetejar.setFont(ComponentsVisuals.FONT_PETITA);
        btnNetejar.setPreferredSize(new Dimension(30, 25));
        btnNetejar.addActionListener(e -> campCerca.setText(""));
        
        panelCerca.add(labelCerca, BorderLayout.WEST);
        panelCerca.add(campCerca, BorderLayout.CENTER);
        panelCerca.add(btnNetejar, BorderLayout.EAST);
        
        add(panelCerca, BorderLayout.NORTH);
    }
    
    /**
     * Aplica el filtre de cerca.
     */
    private void filtrar() {
        String text = campCerca.getText().trim();
        if (text.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            if (columnesCerca >= 0) {
                sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text, columnesCerca));
            } else {
                sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
            }
        }
    }
    
    /**
     * Afegeix un listener de selecció.
     */
    public void afegirListenerSeleccio(Runnable accio) {
        taula.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                accio.run();
            }
        });
    }
    
    /**
     * Afegeix un listener de selecció complet.
     */
    public void afegirListenerSeleccio(ListSelectionListener listener) {
        taula.getSelectionModel().addListSelectionListener(listener);
    }
    
    // ==================== GESTIÓ DE DADES ====================
    
    /**
     * Afegeix una fila a la taula.
     */
    public void afegirFila(Object[] dades) {
        model.addRow(dades);
    }
    
    /**
     * Neteja totes les files de la taula.
     */
    public void netejar() {
        model.setRowCount(0);
    }
    
    /**
     * Actualitza una fila existent.
     */
    public void actualitzarFila(int fila, Object[] dades) {
        for (int i = 0; i < dades.length && i < model.getColumnCount(); i++) {
            model.setValueAt(dades[i], fila, i);
        }
    }
    
    /**
     * Elimina una fila.
     */
    public void eliminarFila(int fila) {
        if (fila >= 0 && fila < model.getRowCount()) {
            model.removeRow(fila);
        }
    }
    
    // ==================== OBTENCIÓ DE DADES ====================
    
    /**
     * Retorna l'índex de la fila seleccionada (-1 si cap).
     */
    public int getFilaSeleccionada() {
        int viewRow = taula.getSelectedRow();
        if (viewRow < 0) return -1;
        return taula.convertRowIndexToModel(viewRow);
    }
    
    /**
     * Retorna el valor d'una cel·la de la fila seleccionada.
     */
    public Object getValorSeleccionat(int columna) {
        int fila = getFilaSeleccionada();
        if (fila < 0) return null;
        return model.getValueAt(fila, columna);
    }
    
    /**
     * Retorna tots els valors de la fila seleccionada.
     */
    public Object[] getFilaSeleccionadaCompleta() {
        int fila = getFilaSeleccionada();
        if (fila < 0) return null;
        Object[] dades = new Object[model.getColumnCount()];
        for (int i = 0; i < model.getColumnCount(); i++) {
            dades[i] = model.getValueAt(fila, i);
        }
        return dades;
    }
    
    /**
     * Retorna el valor d'una cel·la específica.
     */
    public Object getValor(int fila, int columna) {
        return model.getValueAt(fila, columna);
    }
    
    /**
     * Retorna el nombre de files.
     */
    public int getNumFiles() {
        return model.getRowCount();
    }
    
    // ==================== ACCESSORS ====================
    
    /**
     * Retorna la taula interna per configuracions avançades.
     */
    public JTable getTaula() {
        return taula;
    }
    
    /**
     * Retorna el model de la taula.
     */
    public DefaultTableModel getModel() {
        return model;
    }
    
    /**
     * Retorna el sorter per configuracions d'ordenació.
     */
    public TableRowSorter<DefaultTableModel> getSorter() {
        return sorter;
    }
    
    /**
     * Selecciona una fila específica.
     */
    public void seleccionarFila(int fila) {
        if (fila >= 0 && fila < model.getRowCount()) {
            int viewRow = taula.convertRowIndexToView(fila);
            taula.setRowSelectionInterval(viewRow, viewRow);
            taula.scrollRectToVisible(taula.getCellRect(viewRow, 0, true));
        }
    }
    
    /**
     * Deselecciona totes les files.
     */
    public void deseleccionar() {
        taula.clearSelection();
    }
}
