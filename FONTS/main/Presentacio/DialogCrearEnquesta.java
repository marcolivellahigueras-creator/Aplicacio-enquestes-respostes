package Presentacio;

import javax.swing.*;
import java.awt.*;

/**
 * Diàleg per crear una nova enquesta amb les seves preguntes.
 * 
 * DESACOBLAT: Rep EnquestesActions per injecció, no depèn de CtrlPresentacio.
 */
public class DialogCrearEnquesta extends DialogBase {
    private final EnquestesActions actions;
    private JTextField campTitol;
    private JTextArea campDescripcio;
    private String idEnquestaCreada;

    /**
     * Construeix el diàleg per crear una nova enquesta.
     * @param parent finestra pare
     * @param actions interfície d'accions d'enquestes
     */
    public DialogCrearEnquesta(JFrame parent, EnquestesActions actions) {
        super(parent, "Crear Nova Enquesta");
        this.actions = actions;
        inicialitzar();
    }

    @Override
    protected String getTitolDialog() {
        return "Nova Enquesta";
    }

    @Override
    protected Dimension getMidaMinima() {
        return new Dimension(500, 350);
    }

    @Override
    protected String getTextBotoAcceptar() {
        return "Crear";
    }

    @Override
    protected JComponent crearContingut() {
        JPanel formPanel = crearPanelFormulari();
        
        // Camp de títol
        formPanel.add(crearLabelObligatori("Títol:"), constraintsLabel(0));
        
        GridBagConstraints gbcTitol = constraintsCamp(0);
        campTitol = new JTextField(30);
        campTitol.setFont(new Font("SansSerif", Font.PLAIN, 14));
        formPanel.add(campTitol, gbcTitol);

        // Camp de descripció
        formPanel.add(crearLabel("Descripció:"), constraintsLabel(1));
        
        GridBagConstraints gbcDesc = constraintsCamp(1);
        gbcDesc.fill = GridBagConstraints.BOTH;
        gbcDesc.weighty = 1.0;
        campDescripcio = new JTextArea(5, 30);
        campDescripcio.setFont(new Font("SansSerif", Font.PLAIN, 14));
        campDescripcio.setLineWrap(true);
        campDescripcio.setWrapStyleWord(true);
        JScrollPane scrollDescripcio = new JScrollPane(campDescripcio);
        formPanel.add(scrollDescripcio, gbcDesc);

        // Nota
        GridBagConstraints gbcNota = new GridBagConstraints();
        gbcNota.gridx = 0;
        gbcNota.gridy = 2;
        gbcNota.gridwidth = 2;
        gbcNota.fill = GridBagConstraints.HORIZONTAL;
        gbcNota.insets = new Insets(10, 5, 0, 5);
        JLabel notaLabel = new JLabel("* Camp obligatori");
        notaLabel.setFont(new Font("SansSerif", Font.ITALIC, 11));
        notaLabel.setForeground(Color.GRAY);
        formPanel.add(notaLabel, gbcNota);

        return formPanel;
    }

    @Override
    protected boolean processar() {
        String titol = campTitol.getText().trim();
        String descripcio = campDescripcio.getText().trim();

        if (!validarCampNoEmpty(campTitol, "Títol")) {
            return false;
        }

        try {
            String id = "ENQ_" + System.currentTimeMillis();
            idEnquestaCreada = actions.crearEnquesta(id, titol, descripcio);
            
            // Preguntar si vol afegir preguntes
            String[] opcions = {"Sí", "No"};
            int opcio = JOptionPane.showOptionDialog(this,
                "Enquesta creada correctament amb ID: " + id + "\n\nVols afegir preguntes ara?",
                "Enquesta creada",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                opcions,
                opcions[0]);
            
            if (opcio == 0) { // "Sí"
                // Obrir diàleg d'edició després de tancar aquest
                SwingUtilities.invokeLater(() -> {
                    DialogEditarEnquesta dialogEditar = new DialogEditarEnquesta(
                        (JFrame) getOwner(), idEnquestaCreada, actions);
                    dialogEditar.setVisible(true);
                });
            }
            return true;
        } catch (Exception e) {
            mostrarError("Error en crear l'enquesta: " + e.getMessage());
            return false;
        }
    }

    /**
     * Obté l'ID de l'enquesta creada.
     */
    public String getIdEnquestaCreada() {
        return idEnquestaCreada;
    }
}
