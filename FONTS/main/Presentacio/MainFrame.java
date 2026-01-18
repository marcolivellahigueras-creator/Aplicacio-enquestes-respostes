package Presentacio;

import javax.swing.*;
import java.awt.*;

/**
 * Finestra principal de l'aplicació que conté totes les vistes
 * organitzades en pestanyes.
 * 
 * COORDINADOR: Aquesta classe és l'única que coneix CtrlPresentacio.
 * Crea les interfícies d'accions i les injecta als Panels.
 * Els Panels i Dialogs són "tontos" (dumb components) que no coneixen
 * el controlador directament.
 */
public class MainFrame extends JFrame {
    private static final String TITOL_APLICACIO = "Sistema de Gestió d'Enquestes i Clustering";
    private static final int AMPLADA = 1200;
    private static final int ALTURA = 800;

    private final CtrlPresentacio ctrlPresentacio;
    private JTabbedPane tabbedPane;
    private PanelEnquestes panelEnquestes;
    private PanelRespostes panelRespostes;
    private PanelAnalisi panelAnalisi;

    /**
     * Construeix la finestra principal i inicialitza tots els components.
     * MainFrame és el COORDINADOR: crea el controlador i el passa als Panels.
     */
    public MainFrame() {
        // MainFrame crea la única instància de CtrlPresentacio
        this.ctrlPresentacio = new CtrlPresentacio();
        inicialitzarFrame();
        inicialitzarComponents();
        inicialitzarMenu();
    }

    /**
     * Configura les propietats bàsiques de la finestra.
     */
    private void inicialitzarFrame() {
        setTitle(TITOL_APLICACIO);
        setSize(AMPLADA, ALTURA);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Configura el look and feel del sistema
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Mantenir look and feel per defecte
        }
    }

    /**
     * Crea i organitza els components principals de la interfície.
     * Injecta les interfícies d'accions als Panels (Injecció de Dependències).
     */
    private void inicialitzarComponents() {
        // Header amb el títol
        JPanel headerPanel = crearHeaderPanel();
        
        // Panell principal amb pestanyes
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("SansSerif", Font.BOLD, 14));
        
        // Crear els panells de cada secció amb injecció de dependències
        // CtrlPresentacio implementa les tres interfícies
        panelEnquestes = new PanelEnquestes(ctrlPresentacio);
        panelRespostes = new PanelRespostes(ctrlPresentacio);
        panelAnalisi = new PanelAnalisi(ctrlPresentacio);
        
        // Afegir les pestanyes amb icones
        tabbedPane.addTab("📋 Enquestes", null, panelEnquestes, "Gestiona les enquestes");
        tabbedPane.addTab("📝 Respostes", null, panelRespostes, "Gestiona les respostes");
        tabbedPane.addTab("📊 Anàlisi", null, panelAnalisi, "Analitza amb K-means");
        
        // Listener per actualitzar dades en canviar de pestanya
        tabbedPane.addChangeListener(e -> actualitzarPestanyaActual());
        
        // Layout principal
        setLayout(new BorderLayout());
        add(headerPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(crearStatusBar(), BorderLayout.SOUTH);
    }

    /**
     * Crea el panell de capçalera amb el títol de l'aplicació.
     */
    private JPanel crearHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(41, 128, 185));
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel titolLabel = new JLabel(TITOL_APLICACIO);
        titolLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        titolLabel.setForeground(Color.WHITE);
        
        JLabel subtitolLabel = new JLabel("Anàlisi de clustering amb K-means");
        subtitolLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitolLabel.setForeground(new Color(236, 240, 241));
        
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(titolLabel);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(subtitolLabel);
        
        header.add(textPanel, BorderLayout.WEST);
        
        return header;
    }

    /**
     * Crea la barra d'estat inferior.
     */
    private JPanel crearStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        statusBar.setBackground(new Color(248, 249, 250));
        
        JLabel statusLabel = new JLabel("Preparat");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(Color.GRAY);
        
        JLabel versioLabel = new JLabel("v2.0 - PROP 2025-2026");
        versioLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        versioLabel.setForeground(Color.GRAY);
        
        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(versioLabel, BorderLayout.EAST);
        
        return statusBar;
    }

    /**
     * Configura el menú principal de l'aplicació.
     */
    private void inicialitzarMenu() {
        JMenuBar menuBar = new JMenuBar();
        
        // Menú Fitxer
        JMenu menuFitxer = new JMenu("Fitxer");
        menuFitxer.setMnemonic('F');
        
        JMenuItem itemImportarEnquestes = new JMenuItem("Importar enquestes CSV...");
        itemImportarEnquestes.addActionListener(e -> panelEnquestes.importarEnquestes());
        
        JMenuItem itemImportarRespostes = new JMenuItem("Importar respostes CSV...");
        itemImportarRespostes.addActionListener(e -> panelRespostes.importarRespostes());
        
        JMenuItem itemExportarEnquestes = new JMenuItem("Exportar enquestes CSV...");
        itemExportarEnquestes.addActionListener(e -> panelEnquestes.exportarEnquestes());
        
        JMenuItem itemExportarRespostes = new JMenuItem("Exportar respostes CSV...");
        itemExportarRespostes.addActionListener(e -> panelRespostes.exportarRespostes());
        
        JMenuItem itemSortir = new JMenuItem("Sortir");
        itemSortir.addActionListener(e -> confirmarSortida());
        
        menuFitxer.add(itemImportarEnquestes);
        menuFitxer.add(itemImportarRespostes);
        menuFitxer.addSeparator();
        menuFitxer.add(itemExportarEnquestes);
        menuFitxer.add(itemExportarRespostes);
        menuFitxer.addSeparator();
        menuFitxer.add(itemSortir);
        
        // Menú Ajuda
        JMenu menuAjuda = new JMenu("Ajuda");
        menuAjuda.setMnemonic('A');
        
        JMenuItem itemSobre = new JMenuItem("Sobre...");
        itemSobre.addActionListener(e -> mostrarDialogSobre());
        
        menuAjuda.add(itemSobre);
        
        menuBar.add(menuFitxer);
        menuBar.add(menuAjuda);
        
        setJMenuBar(menuBar);
    }

    /**
     * Actualitza les dades de la pestanya seleccionada.
     */
    private void actualitzarPestanyaActual() {
        int index = tabbedPane.getSelectedIndex();
        switch (index) {
            case 0 -> panelEnquestes.actualitzarDades();
            case 1 -> panelRespostes.actualitzarDades();
            case 2 -> panelAnalisi.actualitzarDades();
        }
    }

    /**
     * Demana confirmació abans de tancar l'aplicació.
     */
    private void confirmarSortida() {
        String[] opcions = {"Sí", "No"};
        int opcio = JOptionPane.showOptionDialog(
            this,
            "Estàs segur que vols sortir?\nEls canvis no desats es perdran.",
            "Confirmar sortida",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            opcions,
            opcions[1]
        );
        if (opcio == 0) { // "Sí"
            System.exit(0);
        }
    }

    /**
     * Mostra el diàleg d'informació sobre l'aplicació.
     */
    private void mostrarDialogSobre() {
        String missatge = """
            <html>
            <h2>Sistema de Gestió d'Enquestes i Clustering</h2>
            <p><b>Versió:</b> 2.0</p>
            <p><b>Assignatura:</b> PROP - Projectes de Programació</p>
            <p><b>Curs:</b> 2025-2026 Q1</p>
            <br>
            <p>Aplicació per a la gestió d'enquestes amb anàlisi<br>
            de clústers mitjançant algorismes K-means.</p>
            </html>
            """;
        JOptionPane.showMessageDialog(
            this,
            missatge,
            "Sobre l'aplicació",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * Obté el controlador de presentació.
     */
    public CtrlPresentacio getCtrlPresentacio() {
        return ctrlPresentacio;
    }

    /**
     * Refresca les dades de totes les vistes.
     */
    public void refrescarTot() {
        panelEnquestes.actualitzarDades();
        panelRespostes.actualitzarDades();
        panelAnalisi.actualitzarDades();
    }

    /**
     * Punt d'entrada principal de l'aplicació gràfica.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // Usar look and feel per defecte
            }
            
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
        });
    }
}
