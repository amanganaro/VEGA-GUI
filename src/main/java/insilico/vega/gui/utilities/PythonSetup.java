package insilico.vega.gui.utilities;

import insilico.core.python.Communication;
import insilico.core.python.PythonEnvironments;
import insilico.core.tools.utils.VegaFolders;

import java.io.*;

/**
 * Python-related checks done by the GUI at start-up and at uninstallation. The paths of the local folders come from
 * {@link VegaFolders}; how an environment is made available is decided by the Core {@link PythonEnvironments}, and
 * the conda operations are those of the Core {@link Communication}.
 */
public class PythonSetup {

    /** The environment of the Python models and of the CDDD descriptors. */
    private static final String PYTHON_ENV = "VEGA_global_V4";

    public PythonSetup() {}

    public boolean checkConda() throws IOException, InterruptedException {
        return new Communication().checkConda();
    }

    /**
     * Last step of the uninstallation: deletes everything VEGA installed under its root folder, logs and settings
     * included (log4j has already been shut down when this is called), then the folder itself. Files that are not
     * part of VEGA are left alone, and so is the folder that holds them.
     */
    public void removeLastFolders() throws IOException {
        VegaFolders.removeAll();
    }

    /**
     * @return true if the Python environment can be made available without conda: it is already in the VEGA folder,
     *         or its archive is shipped by this build (win-x64). When false, the Python models need conda, which is
     *         downloaded only if the user agrees.
     */
    public boolean isPythonAvailableWithoutConda() {
        return PythonEnvironments.isAvailableWithoutConda(PYTHON_ENV);
    }

    public boolean removeCondaInstallation() throws IOException, InterruptedException {
        return new Communication().removeCondaInstallation();
    }
}
