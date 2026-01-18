package Drivers;

/**
 * Executable específic per provar el controlador de respostes.
 */
public class DriverCtrlResposta {
    /**
     * Entra directament al menú de respostes per agilitzar les proves.
     */
    public static void main(String[] args) {
        DriverAplicacio driver = new DriverAplicacio();
        try {
            driver.menuRespostes();
        } finally {
            driver.tancar();
        }
    }
}
