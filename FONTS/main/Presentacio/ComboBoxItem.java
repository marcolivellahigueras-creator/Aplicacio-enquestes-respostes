package Presentacio;

/**
 * Classe auxiliar per als items dels combo box.
 * Permet associar un identificador intern amb el text que es mostra a l'usuari.
 */
public class ComboBoxItem {
    private final String id;
    private final String displayText;

    /**
     * Crea un nou item per a un combo box.
     * 
     * @param id identificador intern de l'element
     * @param displayText text que es mostrarà a l'usuari
     */
    public ComboBoxItem(String id, String displayText) {
        this.id = id;
        this.displayText = displayText;
    }

    /**
     * Obté l'identificador intern de l'element.
     * 
     * @return l'identificador
     */
    public String getId() {
        return id;
    }

    /**
     * Retorna el text a mostrar (usat pel JComboBox).
     * 
     * @return el text que es mostra a l'usuari
     */
    @Override
    public String toString() {
        return displayText;
    }
}
