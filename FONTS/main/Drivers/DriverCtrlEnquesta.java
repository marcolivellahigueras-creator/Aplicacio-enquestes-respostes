package Drivers;

/**
 * Executable específic per provar el controlador d'enquestes.
 */
public class DriverCtrlEnquesta {
    /**
     * Inicia només el menú relacionat amb enquestes.
     */
    public static void main(String[] args) {
        DriverAplicacio driver = new DriverAplicacio();
        try {
            driver.menuEnquestes();
        } finally {
            driver.tancar();
        }
    }
}
