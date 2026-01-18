package Presentacio;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

/**
 * Classe base per a tots els diàlegs de l'aplicació.
 * 
 * PATRÓ TEMPLATE METHOD: Defineix l'estructura comuna de tots els diàlegs
 * i permet a les subclasses personalitzar parts específiques.
 * 
 * Elements comuns extrets:
 * - Estructura bàsica (títol, contingut, botons)
 * - Estil visual consistent
 * - Gestió de confirmació/cancel·lació
 * - Mètodes auxiliars per crear components
 * 
 * Suporta dos modes:
 * - Edició: amb botons Acceptar/Cancel·lar
 * - Visualització: només botó Tancar
 */
public abstract class DialogBase extends JDialog {
    
    /** Indica si l'usuari ha confirmat l'acció */
    protected boolean confirmat = false;
    
    /** Panell de botons inferiors */
    protected JPanel panelBotons;
    
    /** Indica si és un diàleg de només visualització */
    protected final boolean nomesVisualitzacio;
    
    /**
     * Constructor base per a diàlegs d'edició modals.
     */
    protected DialogBase(JFrame parent, String titol) {
        this(parent, titol, true, false);
    }
    
    /**
     * Constructor base amb opció de modalitat.
     */
    protected DialogBase(JFrame parent, String titol, boolean modal) {
        this(parent, titol, modal, false);
    }
    
    /**
     * Constructor base complet.
     * @param parent finestra pare
     * @param titol títol de la finestra
     * @param modal si és modal
     * @param nomesVisualitzacio si és un diàleg de només visualització
     */
    protected DialogBase(JFrame parent, String titol, boolean modal, boolean nomesVisualitzacio) {
        super(parent, titol, modal);
        this.nomesVisualitzacio = nomesVisualitzacio;
        configurarDialeg();
    }
    
    /**
     * Configura els paràmetres bàsics del diàleg.
     */
    private void configurarDialeg() {
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Tancar amb ESC
        getRootPane().registerKeyboardAction(
            e -> dispose(),
            KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );
    }
    
    /**
     * Inicialitza el diàleg amb el contingut específic.
     * Les subclasses han de cridar aquest mètode al seu constructor.
     */
    protected void inicialitzar() {
        // Títol (opcional - les subclasses poden sobreescriure)
        JComponent titol = crearCapcalera();
        if (titol != null) {
            add(titol, BorderLayout.NORTH);
        }
        
        // Contingut principal
        add(crearContingut(), BorderLayout.CENTER);
        
        // Botons
        panelBotons = crearPanelBotons();
        add(panelBotons, BorderLayout.SOUTH);
        
        pack();
        setMinimumSize(getMidaMinima());
        setLocationRelativeTo(getParent());
    }
    
    // ==================== MÈTODES ABSTRACTES ====================
    
    /**
     * Retorna el títol a mostrar dins del diàleg.
     */
    protected abstract String getTitolDialog();
    
    /**
     * Crea el contingut principal del diàleg.
     */
    protected abstract JComponent crearContingut();
    
    // ==================== MÈTODES AMB IMPLEMENTACIÓ PER DEFECTE ====================
    
    /**
     * Processa la confirmació del diàleg.
     * Per defecte retorna true. Les subclasses d'edició han de sobreescriure'l.
     * @return true si la validació és correcta
     */
    protected boolean processar() {
        return true;
    }
    
    /**
     * Crea la capçalera del diàleg (per defecte un títol simple).
     * Les subclasses poden sobreescriure'l per crear capçaleres personalitzades.
     */
    protected JComponent crearCapcalera() {
        return ComponentsVisuals.crearTitol(getTitolDialog());
    }
    
    /**
     * Retorna la mida mínima del diàleg.
     * Les subclasses poden sobreescriure'l.
     */
    protected Dimension getMidaMinima() {
        return new Dimension(450, 350);
    }
    
    /**
     * Crea el panell de botons segons el mode del diàleg.
     * Les subclasses poden sobreescriure'l.
     */
    protected JPanel crearPanelBotons() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        
        if (nomesVisualitzacio) {
            JButton btnTancar = ComponentsVisuals.crearBotoPrimari("Tancar");
            btnTancar.addActionListener(e -> dispose());
            panel.add(btnTancar);
        } else {
            JButton btnCancelar = ComponentsVisuals.crearBotoSecundari("Cancel·lar");
            btnCancelar.addActionListener(e -> dispose());
            
            JButton btnAcceptar = ComponentsVisuals.crearBotoExit(getTextBotoAcceptar());
            btnAcceptar.addActionListener(e -> confirmar());
            getRootPane().setDefaultButton(btnAcceptar);
            
            panel.add(btnCancelar);
            panel.add(btnAcceptar);
        }
        
        return panel;
    }
    
    /**
     * Retorna el text del botó d'acceptar.
     * Les subclasses poden sobreescriure'l.
     */
    protected String getTextBotoAcceptar() {
        return "Acceptar";
    }
    
    // ==================== MÈTODES FINALS ====================
    
    /**
     * Processa la confirmació i tanca si és vàlida.
     */
    protected final void confirmar() {
        if (processar()) {
            confirmat = true;
            dispose();
        }
    }
    
    /**
     * Indica si l'usuari ha confirmat l'acció.
     */
    public final boolean isConfirmat() {
        return confirmat;
    }
    
    // ==================== UTILITATS PER A SUBCLASSES ====================
    
    /**
     * Crea un label de formulari.
     */
    protected JLabel crearLabel(String text) {
        return ComponentsVisuals.crearLabel(text);
    }
    
    /**
     * Crea un label per camp obligatori.
     */
    protected JLabel crearLabelObligatori(String text) {
        return ComponentsVisuals.crearLabelObligatori(text);
    }
    
    /**
     * Mostra un error en el diàleg.
     */
    protected void mostrarError(String missatge) {
        ComponentsVisuals.mostrarError(this, missatge);
    }
    
    /**
     * Mostra un avís en el diàleg.
     */
    protected void mostrarAvis(String missatge) {
        ComponentsVisuals.mostrarAvis(this, missatge);
    }
    
    /**
     * Mostra informació en el diàleg.
     */
    protected void mostrarInfo(String missatge) {
        ComponentsVisuals.mostrarInfo(this, missatge);
    }
    
    /**
     * Demana confirmació a l'usuari.
     */
    protected boolean confirmarAccio(String missatge, String titol) {
        return ComponentsVisuals.confirmar(this, missatge, titol);
    }
    
    /**
     * Valida que un camp de text no estigui buit.
     * @return true si el camp és vàlid
     */
    protected boolean validarCampNoEmpty(JTextField camp, String nomCamp) {
        if (camp.getText().trim().isEmpty()) {
            mostrarError("El camp '" + nomCamp + "' és obligatori.");
            camp.requestFocus();
            return false;
        }
        return true;
    }
    
    /**
     * Valida que un àrea de text no estigui buida.
     * @return true si l'àrea és vàlida
     */
    protected boolean validarAreaNoEmpty(JTextArea area, String nomCamp) {
        if (area.getText().trim().isEmpty()) {
            mostrarError("El camp '" + nomCamp + "' és obligatori.");
            area.requestFocus();
            return false;
        }
        return true;
    }
    
    /**
     * Crea un panell de formulari amb GridBagLayout configurat.
     */
    protected JPanel crearPanelFormulari() {
        return new JPanel(new GridBagLayout());
    }
    
    /**
     * Crea constraints per a un label en un formulari.
     */
    protected GridBagConstraints constraintsLabel(int fila) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = fila;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.insets = new Insets(8, 5, 8, 10);
        return gbc;
    }
    
    /**
     * Crea constraints per a un camp en un formulari.
     */
    protected GridBagConstraints constraintsCamp(int fila) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 1;
        gbc.gridy = fila;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(8, 5, 8, 5);
        return gbc;
    }
    
    /**
     * Crea un botó estilitzat (mètode de conveniència).
     */
    protected JButton crearBoto(String text, Color color) {
        return ComponentsVisuals.crearBoto(text, color);
    }
    
    /**
     * Crea un botó petit estilitzat.
     */
    protected JButton crearBotoPetit(String text, Color color) {
        return ComponentsVisuals.crearBotoPetit(text, color);
    }
    
    /**
     * Crea una capçalera decorativa amb fons de color.
     */
    protected JPanel crearCapcaleraDecorada(String titol, String subtitol, Color colorFons) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(colorFons);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel lblTitol = new JLabel(titol);
        lblTitol.setFont(ComponentsVisuals.FONT_TITOL);
        lblTitol.setForeground(Color.WHITE);
        lblTitol.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblTitol);

        if (subtitol != null && !subtitol.isEmpty()) {
            panel.add(Box.createVerticalStrut(5));
            JLabel lblSubtitol = new JLabel(subtitol);
            lblSubtitol.setFont(ComponentsVisuals.FONT_NORMAL);
            lblSubtitol.setForeground(new Color(236, 240, 241));
            lblSubtitol.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(lblSubtitol);
        }

        return panel;
    }
}
