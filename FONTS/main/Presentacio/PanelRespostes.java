package Presentacio;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Panell per a la gestió de respostes: crear, llistar, importar
 * i exportar respostes d'enquestes.
 * 
 * DESACOBLAT: No coneix CtrlPresentacio directament. Utilitza la interfície
 * RespostesActions que li és injectada pel coordinador (MainFrame).
 * Això fa el panell independent, testejable i reusable.
 */
public class PanelRespostes extends JPanel {
    private final RespostesActions actions;
    
    private JComboBox<ComboBoxItem> comboEnquestes;
    private TaulaBase<String[]> taulaRespostes;
    private JButton btnCrear;
    private JButton btnVeureDetalls;
    private JButton btnEditar;
    private JButton btnEliminarSeleccionada;
    private JButton btnEliminarTot;
    private JButton btnImportar;
    private JButton btnExportar;
    private JLabel labelInfoEnquesta;

    /**
     * Construeix el panell de respostes.
     * @param actions interfície per executar les accions de respostes
     */
    public PanelRespostes(RespostesActions actions) {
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

        // Panel superior
        add(crearPanelSuperior(), BorderLayout.NORTH);

        // Taula central
        taulaRespostes = new TaulaBase<>(new String[]{"ID Resposta", "Nº Respostes", "Estat"});
        taulaRespostes.afegirCerca();
        taulaRespostes.afegirListenerSeleccio(this::actualitzarEstatBotons);
        
        // Doble clic per veure detalls
        taulaRespostes.getTaula().addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && taulaRespostes.getFilaSeleccionada() >= 0) {
                    veureDetallsResposta();
                }
            }
        });
        
        add(taulaRespostes, BorderLayout.CENTER);

        // Panel lateral amb botons
        add(crearPanelBotons(), BorderLayout.EAST);
    }

    /**
     * Crea el panell superior amb selector d'enquesta i informació.
     */
    private JPanel crearPanelSuperior() {
        JPanel panel = new JPanel(new BorderLayout(15, 10));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // Títol
        add(ComponentsVisuals.crearTitolGran("Gestió de Respostes"), BorderLayout.NORTH);

        // Panel de selecció d'enquesta
        JPanel panelSeleccio = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelSeleccio.setOpaque(false);
        
        JLabel labelEnquesta = new JLabel("Enquesta:");
        labelEnquesta.setFont(new Font("SansSerif", Font.BOLD, 13));
        
        comboEnquestes = new JComboBox<>();
        comboEnquestes.setFont(new Font("SansSerif", Font.PLAIN, 13));
        comboEnquestes.setPreferredSize(new Dimension(300, 30));
        comboEnquestes.addActionListener(e -> actualitzarRespostesEnquesta());
        
        labelInfoEnquesta = new JLabel("");
        labelInfoEnquesta.setFont(new Font("SansSerif", Font.ITALIC, 12));
        labelInfoEnquesta.setForeground(Color.GRAY);
        
        panelSeleccio.add(labelEnquesta);
        panelSeleccio.add(comboEnquestes);
        panelSeleccio.add(labelInfoEnquesta);

        panel.add(panelSeleccio, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Crea el panell lateral amb els botons d'accions.
     */
    private JPanel crearPanelBotons() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 5));
        panel.setOpaque(false);
        
        btnCrear = ComponentsVisuals.crearBotoExit("➕ Nova Resposta");
        btnCrear.addActionListener(e -> crearResposta());
        
        btnVeureDetalls = ComponentsVisuals.crearBotoPrimari("👁️ Veure Detalls");
        btnVeureDetalls.addActionListener(e -> veureDetallsResposta());
        btnVeureDetalls.setEnabled(false);
        
        btnEditar = ComponentsVisuals.crearBotoPrimari("✏️ Editar");
        btnEditar.addActionListener(e -> editarResposta());
        btnEditar.setEnabled(false);
        
        btnEliminarSeleccionada = ComponentsVisuals.crearBotoPerill("🗑️ Eliminar");
        btnEliminarSeleccionada.addActionListener(e -> eliminarRespostaSeleccionada());
        btnEliminarSeleccionada.setEnabled(false);
        
        btnEliminarTot = ComponentsVisuals.crearBotoPerill("🗑️ Eliminar Tot");
        btnEliminarTot.addActionListener(e -> eliminarTotesRespostes());
        
        btnImportar = ComponentsVisuals.crearBotoPrimari("📥 Importar CSV");
        btnImportar.addActionListener(e -> importarRespostes());
        
        btnExportar = ComponentsVisuals.crearBotoPrimari("📤 Exportar CSV");
        btnExportar.addActionListener(e -> exportarRespostes());
        
        panel.add(btnCrear);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btnVeureDetalls);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btnEditar);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btnEliminarSeleccionada);
        panel.add(Box.createVerticalStrut(10));
        panel.add(btnEliminarTot);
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
        boolean seleccionat = taulaRespostes.getFilaSeleccionada() != -1;
        boolean teEnquesta = comboEnquestes.getSelectedItem() != null;
        btnVeureDetalls.setEnabled(seleccionat);
        btnEditar.setEnabled(seleccionat);
        btnEliminarSeleccionada.setEnabled(seleccionat);
        btnCrear.setEnabled(teEnquesta);
        btnEliminarTot.setEnabled(teEnquesta && taulaRespostes.getModel().getRowCount() > 0);
        btnExportar.setEnabled(teEnquesta && taulaRespostes.getModel().getRowCount() > 0);
    }

    /**
     * Actualitza el llistat d'enquestes i les respostes mostrades.
     */
    public void actualitzarDades() {
        actualitzarComboEnquestes();
        actualitzarRespostesEnquesta();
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
     * Actualitza el combo box d'enquestes.
     */
    private void actualitzarComboEnquestes() {
        comboEnquestes.removeAllItems();
        List<String[]> enquestes = actions.llistarEnquestes();
        for (String[] enquesta : enquestes) {
            // enquesta = [id, titol, descripcio, numPreguntes]
            comboEnquestes.addItem(new ComboBoxItem(enquesta[0], 
                enquesta[1] + " (" + enquesta[0] + ")"));
        }
        if (enquestes.isEmpty()) {
            labelInfoEnquesta.setText("No hi ha enquestes carregades");
        }
    }

    /**
     * Actualitza la taula de respostes segons l'enquesta seleccionada.
     */
    private void actualitzarRespostesEnquesta() {
        taulaRespostes.netejar();
        ComboBoxItem item = (ComboBoxItem) comboEnquestes.getSelectedItem();
        
        if (item != null) {
            String idEnquesta = item.getId();
            java.util.Map<String, String> dadesEnquesta = actions.obtenirDadesEnquesta(idEnquesta);
            
            if (dadesEnquesta != null) {
                int numPreguntes = Integer.parseInt(dadesEnquesta.get("numPreguntes"));
                labelInfoEnquesta.setText("(" + numPreguntes + " preguntes)");
                
                List<String[]> respostes = actions.llistarRespostes(idEnquesta);
                for (String[] resposta : respostes) {
                    // resposta = [idResposta, numRespostes, estat]
                    int numRespostes = Integer.parseInt(resposta[1]);
                    String estat = numRespostes >= numPreguntes ? "Completa" : 
                                   "Parcial (" + numRespostes + "/" + numPreguntes + ")";
                    Object[] fila = {
                        resposta[0],
                        numRespostes,
                        estat
                    };
                    taulaRespostes.afegirFila(fila);
                }
            }
        } else {
            labelInfoEnquesta.setText("");
        }
        actualitzarEstatBotons();
    }

    /**
     * Obre el diàleg per crear una nova resposta.
     */
    private void crearResposta() {
        ComboBoxItem item = (ComboBoxItem) comboEnquestes.getSelectedItem();
        if (item == null) {
            mostrarError("Selecciona una enquesta primer.");
            return;
        }
        
        String idEnquesta = item.getId();
        java.util.Map<String, String> dadesEnquesta = actions.obtenirDadesEnquesta(idEnquesta);
        
        if (dadesEnquesta != null && "0".equals(dadesEnquesta.get("numPreguntes"))) {
            mostrarError("L'enquesta no té preguntes definides.");
            return;
        }
        
        DialogCrearResposta dialog = new DialogCrearResposta(
            (JFrame) SwingUtilities.getWindowAncestor(this), 
            idEnquesta,
            actions
        );
        dialog.setVisible(true);
        if (dialog.isConfirmat()) {
            actualitzarRespostesEnquesta();
        }
    }

    /**
     * Mostra els detalls de la resposta seleccionada.
     */
    private void veureDetallsResposta() {
        String idResposta = (String) taulaRespostes.getValorSeleccionat(0);
        if (idResposta == null) return;
        
        ComboBoxItem item = (ComboBoxItem) comboEnquestes.getSelectedItem();
        if (item == null) return;
        
        DialogDetallsResposta dialog = new DialogDetallsResposta(
            (JFrame) SwingUtilities.getWindowAncestor(this), 
            item.getId(),
            idResposta,
            actions
        );
        dialog.setVisible(true);
    }

    /**
     * Edita la resposta seleccionada.
     */
    private void editarResposta() {
        String idResposta = (String) taulaRespostes.getValorSeleccionat(0);
        if (idResposta == null) return;
        
        ComboBoxItem item = (ComboBoxItem) comboEnquestes.getSelectedItem();
        if (item == null) return;
        
        DialogEditarResposta dialog = new DialogEditarResposta(
            (JFrame) SwingUtilities.getWindowAncestor(this), 
            item.getId(),
            idResposta,
            actions
        );
        dialog.setVisible(true);
        if (dialog.isConfirmat()) {
            actualitzarRespostesEnquesta();
        }
    }

    /**
     * Elimina la resposta seleccionada.
     */
    private void eliminarRespostaSeleccionada() {
        String idResposta = (String) taulaRespostes.getValorSeleccionat(0);
        if (idResposta == null) return;
        
        Object[] opcions = {"Confirmar", "Cancel·lar"};
        int opcio = JOptionPane.showOptionDialog(
            this,
            "Estàs segur que vols eliminar la resposta \"" + idResposta + "\"?",
            "Confirmar eliminació",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE,
            null,
            opcions,
            opcions[1]
        );
        
        if (opcio == 0) { // 0 = Confirmar
            try {
                ComboBoxItem item = (ComboBoxItem) comboEnquestes.getSelectedItem();
                if (item != null) {
                    actions.eliminarResposta(item.getId(), idResposta);
                    actualitzarRespostesEnquesta();
                    mostrarInfo("Resposta eliminada correctament.");
                }
            } catch (Exception e) {
                mostrarError("Error en eliminar la resposta: " + e.getMessage());
            }
        }
    }

    /**
     * Elimina totes les respostes de l'enquesta seleccionada.
     */
    private void eliminarTotesRespostes() {
        ComboBoxItem item = (ComboBoxItem) comboEnquestes.getSelectedItem();
        if (item == null) return;
        
        Object[] opcions = {"Confirmar", "Cancel·lar"};
        int opcio = JOptionPane.showOptionDialog(
            this,
            "Estàs segur que vols eliminar TOTES les respostes d'aquesta enquesta?",
            "Confirmar eliminació",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE,
            null,
            opcions,
            opcions[1]
        );
        
        if (opcio == 0) { // 0 = Confirmar
            try {
                actions.eliminarRespostesEnquesta(item.getId());
                actualitzarRespostesEnquesta();
                mostrarInfo("Respostes eliminades correctament.");
            } catch (Exception e) {
                mostrarError("Error en eliminar les respostes: " + e.getMessage());
            }
        }
    }

    /**
     * Importa respostes des d'un fitxer CSV.
     */
    public void importarRespostes() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Selecciona el fitxer CSV de respostes");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fitxers CSV", "csv"));
        
        File dirInicial = new File(System.getProperty("user.dir") + "/../EXE");
        if (dirInicial.exists()) {
            fileChooser.setCurrentDirectory(dirInicial);
        }
        
        int resultat = fileChooser.showOpenDialog(this);
        if (resultat == JFileChooser.APPROVE_OPTION) {
            File fitxer = fileChooser.getSelectedFile();
            try {
                int importades = actions.importarRespostesCsv(fitxer.toPath());
                if (importades == 0) {
                    JOptionPane.showMessageDialog(this,
                        "No s'ha pogut importar cap resposta del fitxer:\n" + fitxer.getName() +
                        "\n\nComprova que el fitxer tingui el format correcte i que\nl'enquesta corresponent existeixi.",
                        "Cap resposta importada",
                        JOptionPane.WARNING_MESSAGE);
                } else {
                    actualitzarDades();
                    mostrarInfo("Respostes importades correctament des de:\n" + fitxer.getName() +
                        "\n\nNoves respostes afegides: " + importades);
                }
            } catch (IOException e) {
                mostrarError("Error en llegir el fitxer:\n" + e.getMessage());
            } catch (IllegalArgumentException e) {
                mostrarError("El fitxer no té el format correcte:\n" + e.getMessage());
            } catch (Exception e) {
                mostrarError("Error inesperat en importar les respostes:\n" + e.getMessage());
            }
        }
    }

    /**
     * Exporta les respostes a un fitxer CSV.
     */
    public void exportarRespostes() {
        ComboBoxItem item = (ComboBoxItem) comboEnquestes.getSelectedItem();
        if (item == null) {
            mostrarError("Selecciona una enquesta primer.");
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Desa el fitxer CSV de respostes");
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fitxers CSV", "csv"));
        fileChooser.setSelectedFile(new File("respostes_exportades.csv"));
        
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
                List<String> ids = actions.obtenirIdsRespostes(item.getId());
                actions.exportarRespostesCsv(fitxer.toPath(), item.getId(), ids);
                mostrarInfo("Respostes exportades correctament a:\n" + fitxer.getName());
            } catch (IOException e) {
                mostrarError("Error en exportar les respostes:\n" + e.getMessage());
            }
        }
    }
}
