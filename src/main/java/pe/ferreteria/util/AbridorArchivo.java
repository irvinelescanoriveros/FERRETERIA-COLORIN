
package pe.ferreteria.util;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;

/**
 * Abre un archivo (por ejemplo un PDF) con el programa predeterminado del sistema.
 *
 * En Windows usa el manejador de archivos del sistema, que funciona aunque
 * Desktop.open() no haga nada. En otros sistemas usa Desktop.
 */
public final class AbridorArchivo {

    private AbridorArchivo() {
    }

    public static void abrir(File archivo) throws IOException {

        if (archivo == null || !archivo.exists()) {
            throw new IOException("No se encontró el archivo:\n" + archivo);
        }

        String sistema = System.getProperty("os.name", "").toLowerCase();

        if (sistema.contains("win")) {
            new ProcessBuilder(
                    "rundll32",
                    "url.dll,FileProtocolHandler",
                    archivo.getAbsolutePath()
            ).start();
            return;
        }

        if (!Desktop.isDesktopSupported()) {
            throw new IOException("No se puede abrir el archivo automáticamente.");
        }

        Desktop.getDesktop().open(archivo);
    }
}
