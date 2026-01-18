package Drivers;

/**
 * Executable específic per provar el controlador d'anàlisi.
 */
public class DriverCtrlAnalisi {
    /**
     * Llença directament el menú d'anàlisi per facilitar proves dirigides.
     */
    public static void main(String[] args) {
        DriverAplicacio driver = new DriverAplicacio();
        try {
            driver.menuAnalisi();
        } finally {
            driver.tancar();
        }
    }
}
