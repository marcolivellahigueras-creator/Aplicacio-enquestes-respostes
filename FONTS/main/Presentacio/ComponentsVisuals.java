package Presentacio;

import javax.swing.*;
import java.awt.*;

/**
 * Classe utilitària amb components visuals reutilitzables per a tota la capa de presentació.
 * 
 * PATRÓ FACTORY: Proporciona mètodes estàtics per crear components amb estil consistent.
 * 
 * Avantatges:
 * - Estil visual unificat a tota l'aplicació
 * - Evita duplicació de codi en diàlegs i panells
 * - Facilita canvis d'estil globals
 * - Components testejats i reutilitzables
 */
public final class ComponentsVisuals {
    
    // ==================== PALETA DE COLORS ====================
    
    /** Color primari (blau) */
    public static final Color COLOR_PRIMARI = new Color(41, 128, 185);
    /** Color d'èxit (verd) */
    public static final Color COLOR_EXIT = new Color(46, 204, 113);
    /** Color de perill (vermell) */
    public static final Color COLOR_PERILL = new Color(231, 76, 60);
    /** Color d'advertència (taronja) */
    public static final Color COLOR_ADVERTENCIA = new Color(243, 156, 18);
    /** Color secundari (gris) */
    public static final Color COLOR_SECUNDARI = new Color(149, 165, 166);
    /** Color de fons */
    public static final Color COLOR_FONS = Color.WHITE;
    /** Color de text secundari */
    public static final Color COLOR_TEXT_SECUNDARI = Color.GRAY;
    /** Color morat per accions especials */
    public static final Color COLOR_ESPECIAL = new Color(155, 89, 182);
    
    // ==================== FONTS ====================
    
    /** Font per títols grans */
    public static final Font FONT_TITOL_GRAN = new Font("SansSerif", Font.BOLD, 20);
    /** Font per títols */
    public static final Font FONT_TITOL = new Font("SansSerif", Font.BOLD, 18);
    /** Font per subtítols */
    public static final Font FONT_SUBTITOL = new Font("SansSerif", Font.BOLD, 14);
    /** Font normal */
    public static final Font FONT_NORMAL = new Font("SansSerif", Font.PLAIN, 13);
    /** Font petita */
    public static final Font FONT_PETITA = new Font("SansSerif", Font.PLAIN, 12);
    /** Font cursiva per notes */
    public static final Font FONT_NOTA = new Font("SansSerif", Font.ITALIC, 11);
    
    // Constructor privat per evitar instanciació
    private ComponentsVisuals() {}
    
    // ==================== CREACIÓ DE TÍTOLS ====================
    
    /**
     * Crea un títol gran per a panells principals.
     */
    public static JLabel crearTitolGran(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_TITOL_GRAN);
        label.setForeground(COLOR_PRIMARI);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        return label;
    }
    
    /**
     * Crea un títol estàndard.
     */
    public static JLabel crearTitol(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_TITOL);
        label.setForeground(COLOR_PRIMARI);
        return label;
    }
    
    /**
     * Crea un subtítol.
     */
    public static JLabel crearSubtitol(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SUBTITOL);
        label.setForeground(COLOR_TEXT_SECUNDARI);
        return label;
    }
    
    // ==================== CREACIÓ DE LABELS ====================
    
    /**
     * Crea un label estàndard per formularis.
     */
    public static JLabel crearLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_NORMAL);
        return label;
    }
    
    /**
     * Crea un label per camps obligatoris (amb asterisc).
     */
    public static JLabel crearLabelObligatori(String text) {
        JLabel label = new JLabel(text + " *");
        label.setFont(FONT_NORMAL);
        return label;
    }
    
    /**
     * Crea una nota informativa.
     */
    public static JLabel crearNota(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_NOTA);
        label.setForeground(COLOR_TEXT_SECUNDARI);
        return label;
    }
    
    // ==================== CREACIÓ DE BOTONS ====================
    
    /**
     * Crea un botó amb estil personalitzat.
     */
    public static JButton crearBoto(String text, Color color) {
        JButton boto = new JButton(text);
        boto.setFont(FONT_NORMAL);
        boto.setBackground(color);
        boto.setForeground(Color.WHITE);
        boto.setFocusPainted(false);
        boto.setBorderPainted(false);
        boto.setOpaque(true);
        boto.setCursor(new Cursor(Cursor.HAND_CURSOR));
        boto.setPreferredSize(new Dimension(160, 35));
        boto.setMaximumSize(new Dimension(180, 35));
        
        // Efecte hover
        Color colorOriginal = color;
        boto.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (boto.isEnabled()) {
                    boto.setBackground(colorOriginal.darker());
                }
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                boto.setBackground(colorOriginal);
            }
        });
        
        return boto;
    }
    
    /**
     * Crea un botó primari (blau).
     */
    public static JButton crearBotoPrimari(String text) {
        return crearBoto(text, COLOR_PRIMARI);
    }
    
    /**
     * Crea un botó d'èxit (verd).
     */
    public static JButton crearBotoExit(String text) {
        return crearBoto(text, COLOR_EXIT);
    }
    
    /**
     * Crea un botó de perill (vermell).
     */
    public static JButton crearBotoPerill(String text) {
        return crearBoto(text, COLOR_PERILL);
    }
    
    /**
     * Crea un botó secundari (gris).
     */
    public static JButton crearBotoSecundari(String text) {
        return crearBoto(text, COLOR_SECUNDARI);
    }
    
    /**
     * Crea un botó petit per barres d'eines.
     */
    public static JButton crearBotoPetit(String text, Color color) {
        JButton boto = crearBoto(text, color);
        boto.setFont(FONT_PETITA);
        boto.setPreferredSize(new Dimension(110, 28));
        boto.setMaximumSize(new Dimension(120, 28));
        return boto;
    }
    
    // ==================== CREACIÓ DE CAMPS DE TEXT ====================
    
    /**
     * Crea un camp de text estàndard.
     */
    public static JTextField crearCampText(int columnes) {
        JTextField camp = new JTextField(columnes);
        camp.setFont(FONT_NORMAL);
        return camp;
    }
    
    /**
     * Crea un camp de text amb placeholder.
     */
    public static JTextField crearCampTextAmbPlaceholder(int columnes, String placeholder) {
        JTextField camp = new JTextField(columnes);
        camp.setFont(FONT_NORMAL);
        camp.setForeground(COLOR_TEXT_SECUNDARI);
        camp.setText(placeholder);
        
        camp.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                if (camp.getText().equals(placeholder)) {
                    camp.setText("");
                    camp.setForeground(Color.BLACK);
                }
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                if (camp.getText().isEmpty()) {
                    camp.setForeground(COLOR_TEXT_SECUNDARI);
                    camp.setText(placeholder);
                }
            }
        });
        
        return camp;
    }
    
    /**
     * Crea un àrea de text amb scroll.
     */
    public static JScrollPane crearAreaText(int files, int columnes) {
        JTextArea area = new JTextArea(files, columnes);
        area.setFont(FONT_NORMAL);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return new JScrollPane(area);
    }
    
    // ==================== CREACIÓ DE SEPARADORS ====================
    
    /**
     * Crea un separador horitzontal.
     */
    public static JSeparator crearSeparador() {
        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setPreferredSize(new Dimension(150, 2));
        sep.setMaximumSize(new Dimension(200, 2));
        return sep;
    }
    
    /**
     * Crea un separador vertical.
     */
    public static JSeparator crearSeparadorVertical() {
        return new JSeparator(SwingConstants.VERTICAL);
    }
    
    // ==================== CREACIÓ DE PANELLS ====================
    
    /**
     * Crea un panell amb marges estàndard.
     */
    public static JPanel crearPanelAmbMarges() {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        panel.setBackground(COLOR_FONS);
        return panel;
    }
    
    /**
     * Crea un panell amb títol (TitledBorder).
     */
    public static JPanel crearPanelAmbTitol(String titol) {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createTitledBorder(titol));
        return panel;
    }
    
    /**
     * Crea un panell de botons alineat a la dreta.
     */
    public static JPanel crearPanelBotons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        panel.setOpaque(false);
        return panel;
    }
    
    /**
     * Crea un panell de botons vertical.
     */
    public static JPanel crearPanelBotonsVertical() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        return panel;
    }
    
    // ==================== UTILITATS ====================
    
    /**
     * Mostra un diàleg de confirmació.
     * @return true si l'usuari confirma
     */
    public static boolean confirmar(Component parent, String missatge, String titol) {
        Object[] opcions = {"Confirmar", "Cancel·lar"};
        int opcio = JOptionPane.showOptionDialog(
            parent, 
            missatge, 
            titol,
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            opcions,
            opcions[1]
        );
        return opcio == 0; // 0 = Confirmar
    }
    
    /**
     * Mostra un diàleg de confirmació d'eliminació.
     */
    public static boolean confirmarEliminacio(Component parent, String element) {
        return confirmar(parent,
            "Estàs segur que vols eliminar:\n" + element + "\n\nAquesta acció no es pot desfer.",
            "Confirmar eliminació"
        );
    }
    
    /**
     * Mostra un missatge d'error.
     */
    public static void mostrarError(Component parent, String missatge) {
        JOptionPane.showMessageDialog(parent, missatge, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    /**
     * Mostra un missatge informatiu.
     */
    public static void mostrarInfo(Component parent, String missatge) {
        JOptionPane.showMessageDialog(parent, missatge, "Informació", JOptionPane.INFORMATION_MESSAGE);
    }
    
    /**
     * Mostra un avís.
     */
    public static void mostrarAvis(Component parent, String missatge) {
        JOptionPane.showMessageDialog(parent, missatge, "Avís", JOptionPane.WARNING_MESSAGE);
    }
}
