package Presentacio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Panell per a la gestió d'enquestes: crear, editar, llistar,
 * importar i exportar enquestes.
 * 
 * DESACOBLAT: No coneix CtrlPresentacio directament. Utilitza la interfície
 * EnquestesActions que li és injectada pel coordinador (MainFrame).
 * Això fa el panell independent, testejable i reusable.
 */
public class PanelEnquestes extends JPanel {
    private final EnquestesActions actions;
    
    private TaulaBase<String[]> taulaEnquestes;
    private JButton btnCrear;
    private JButton btnEditar;
    private JButton btnEliminar;
    private JButton btnImportar;
    private JButton btnExportar;
    private JButton btnVeureDetalls;

    /**
     * Construeix el panell d'enquestes.
     * @param actions interfície per executar les accions d'enquestes
     */
    public PanelEnquestes(EnquestesActions actions) {
        this.actions = actions;
        inicialitzarComponents();
        actualitzarDades();
    }

    /**
     * Inicialitza tots els components de la interfície.
     */
    private void inicialitzarComponents() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 0));
        setBackground(Color.WHITE);

        // Títol
        add(ComponentsVisuals.crearTitolGran("Gestió d'Enquestes"), BorderLayout.NORTH);

        // Taula central
        taulaEnquestes = new TaulaBase<>(new String[]{"ID", "Títol", "Descripció", "Nº Preguntes"});
        taulaEnquestes.afegirCerca();
        taulaEnquestes.afegirListenerSeleccio(this::actualitzarEstatBotons);
        
        // Configurar amplades de columnes
        taulaEnquestes.getTaula().getColumnModel().getColumn(0).setPreferredWidth(150);
        taulaEnquestes.getTaula().getColumnModel().getColumn(1).setPreferredWidth(200);
        taulaEnquestes.getTaula().getColumnModel().getColumn(2).setPreferredWidth(300);
        taulaEnquestes.getTaula().getColumnModel().getColumn(3).setPreferredWidth(100);
        
        // Doble clic per veure detalls
        taulaEnquestes.getTaula().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && taulaEnquestes.getFilaSeleccionada() >= 0) {
                    veureDetalls();
                }
            }
        });
        
        add(taulaEnquestes, BorderLayout.CENTER);

        // Panel lateral amb botons
        add(crearPanelBotons(), BorderLayout.EAST);
    }

    /**
     * Crea el panell lateral amb els botons d'accions.
     */
    private JPanel crearPanelBotons() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 5));
        panel.setOpaque(false);
        
        btnCrear = ComponentsVisuals.crearBotoExit("➕ Crear Enquesta");
        btnCrear.addActionListener(e -> crearEnquesta());
        
        btnEditar = ComponentsVisuals.crearBotoPrimari("✏️ Editar");
        btnEditar.addActionListener(e -> editarEnquesta());
        btnEditar.setEnabled(false);
        
        btnVeureDetalls = ComponentsVisuals.crearBotoPrimari("👁️ Veure Detalls");
        btnVeureDetalls.addActionListener(e -> veureDetalls());
        btnVeureDetalls.setEnabled(false);
        
        btnEliminar = ComponentsVisuals.crearBotoPerill("🗑️ Eliminar");
        btnEliminar.addActionListener(e -> eliminarEnquesta());
        btnEliminar.setEnabled(false);
        
        btnImportar = ComponentsVisuals.crearBotoPrimari("📥 Importar CSV");
        btnImportar.addActionListener(e -> importarEnquestes());
        
        btnExportar = ComponentsVisuals.crearBotoPrimari("📤 Exportar CSV");
        btnExportar.addActionListener(e -> exportarEnquestes());
        
        panel.add(btnCrear);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btnEditar);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btnVeureDetalls);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btnEliminar);
        panel.add(Box.createVerticalStrut(30));
        panel.add(ComponentsVisuals.crearSeparador());
        panel.add(Box.createVerticalStrut(30));
        panel.add(btnImportar);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btnExportar);
        panel.add(Box.createVerticalGlue());
        
        return panel;
    }

    /**
     * Actualitza l'estat dels botons segons la selecció.
     */
    private void actualitzarEstatBotons() {
        boolean seleccionat = taulaEnquestes.getFilaSeleccionada() != -1;
        btnEditar.setEnabled(seleccionat);
        btnVeureDetalls.setEnabled(seleccionat);
        btnEliminar.setEnabled(seleccionat);
    }

    /**
     * Actualitza les dades de la taula amb les enquestes actuals.
     */
    public void actualitzarDades() {
        taulaEnquestes.netejar();
        
        // llistarEnquestes() retorna List<String[]> amb [id, titol, descripcio, numPreguntes]
        List<String[]> enquestes = actions.llistarEnquestes();
        for (String[] enquesta : enquestes) {
            taulaEnquestes.afegirFila(enquesta);
        }
    }

    public void mostrarError(String missatge) {
        JOptionPane.showMessageDialog(this, missatge, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public void mostrarInfo(String missatge) {
        JOptionPane.showMessageDialog(this, missatge, "Informació", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Obre el diàleg per crear una nova enquesta.
     */
    private void crearEnquesta() {
        DialogCrearEnquesta dialog = new DialogCrearEnquesta(
            (JFrame) SwingUtilities.getWindowAncestor(this),
            actions
        );
        dialog.setVisible(true);
        if (dialog.isConfirmat()) {
            actualitzarDades();
        }
    }

    /**
     * Obre el diàleg per editar l'enquesta seleccionada.
     */
    private void editarEnquesta() {
        String idEnquesta = (String) taulaEnquestes.getValorSeleccionat(0);
        if (idEnquesta == null) return;
        
        DialogEditarEnquesta dialog = new DialogEditarEnquesta(
            (JFrame) SwingUtilities.getWindowAncestor(this), 
            idEnquesta,
            actions
        );
        dialog.setVisible(true);
        if (dialog.isModificat()) {
            actualitzarDades();
        }
    }

    /**
     * Mostra els detalls de l'enquesta seleccionada.
     */
    private void veureDetalls() {
        String idEnquesta = (String) taulaEnquestes.getValorSeleccionat(0);
        if (idEnquesta == null) return;
        
        DialogDetallsEnquesta dialog = new DialogDetallsEnquesta(
            (JFrame) SwingUtilities.getWindowAncestor(this), 
            idEnquesta,
            actions
        );
        dialog.setVisible(true);
    }

    /**
     * Elimina l'enquesta seleccionada prèvia confirmació.
     */
    private void eliminarEnquesta() {
        String idEnquesta = (String) taulaEnquestes.getValorSeleccionat(0);
        String titol = (String) taulaEnquestes.getValorSeleccionat(1);
        if (idEnquesta == null) return;
        
        Object[] opcions = {"Confirmar", "Cancel·lar"};
        int opcio = JOptionPane.showOptionDialog(
            this,
            "Estàs segur que vols eliminar l'enquesta?\n\n" +
            "ID: " + idEnquesta + "\n" +
            "Títol: " + titol + "\n\n" +
            "Aquesta acció també eliminarà totes les respostes associades.",
            "Confirmar eliminació",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE,
            null,
            opcions,
            opcions[1]
        );
        
        if (opcio == 0) { // 0 = Confirmar
            try {
                actions.eliminarEnquesta(idEnquesta);
                actualitzarDades();
                mostrarInfo("Enquesta eliminada correctament.");
            } catch (Exception e) {
                mostrarError("Error en eliminar l'enquesta: " + e.getMessage());
            }
        }
    }

    /**
     * Importa enquestes des d'un fitxer CSV.
     */
    public void importarEnquestes() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Selecciona el fitxer CSV d'enquestes");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fitxers CSV", "csv"));
        
        File dirInicial = new File(System.getProperty("user.dir") + "/../EXE");
        if (dirInicial.exists()) {
            fileChooser.setCurrentDirectory(dirInicial);
        }
        
        int resultat = fileChooser.showOpenDialog(this);
        if (resultat == JFileChooser.APPROVE_OPTION) {
            File fitxer = fileChooser.getSelectedFile();
            try {
                int importades = actions.importarEnquestesCsv(fitxer.toPath());
                if (importades == 0) {
                    JOptionPane.showMessageDialog(this,
                        "No s'ha pogut importar cap enquesta del fitxer:\n" + fitxer.getName() +
                        "\n\nComprova que el fitxer tingui el format correcte.",
                        "Cap enquesta importada",
                        JOptionPane.WARNING_MESSAGE);
                } else {
                    actualitzarDades();
                    mostrarInfo("Enquestes importades correctament des de:\n" + fitxer.getName() + 
                        "\n\nNoves enquestes afegides: " + importades);
                }
            } catch (IOException e) {
                mostrarError("Error en llegir el fitxer:\n" + e.getMessage());
            } catch (IllegalArgumentException e) {
                mostrarError("El fitxer no té el format correcte:\n" + e.getMessage());
            } catch (Exception e) {
                mostrarError("Error inesperat en importar les enquestes:\n" + e.getMessage());
            }
        }
    }

    /**
     * Exporta les enquestes a un fitxer CSV.
     */
    public void exportarEnquestes() {
        List<String[]> enquestes = actions.llistarEnquestes();
        if (enquestes.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No hi ha enquestes per exportar.",
                "Avís",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Desa el fitxer CSV d'enquestes");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fitxers CSV", "csv"));
        fileChooser.setSelectedFile(new File("enquestes_exportades.csv"));
        
        File dirInicial = new File(System.getProperty("user.dir") + "/../EXE");
        if (dirInicial.exists()) {
            fileChooser.setCurrentDirectory(dirInicial);
        }
        
        int resultat = fileChooser.showSaveDialog(this);
        if (resultat == JFileChooser.APPROVE_OPTION) {
            File fitxer = fileChooser.getSelectedFile();
            if (!fitxer.getName().endsWith(".csv")) {
                fitxer = new File(fitxer.getAbsolutePath() + ".csv");
            }
            try {
                // Obtenim els IDs de les enquestes
                List<String> ids = actions.obtenirIdsEnquestes();
                actions.exportarEnquestesCsv(fitxer.toPath(), ids);
                mostrarInfo("Enquestes exportades correctament a:\n" + fitxer.getName());
            } catch (IOException e) {
                mostrarError("Error en exportar les enquestes:\n" + e.getMessage());
            }
        }
    }
}
