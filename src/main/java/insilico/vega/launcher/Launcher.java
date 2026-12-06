package insilico.vega.launcher;

import insilico.core.ad.ADCheckIndices;
import insilico.core.tools.utils.VegaFolders;
import insilico.core.tools.utils.VegaFolders.VegaFolder;
import insilico.vega.gui.FrameMain;
import insilico.vega.gui.resources.VegaSettings;
import insilico.vega.gui.resources.VegaVersion;

/**
 *
 * @author Alberto Manganaro <a.manganaro@kode-solutions.net>
 */
public class Launcher {

    /** System property read by log4j2.properties for the log folder. */
    private static final String LOG_FOLDER_PROPERTY = "vega.logs";

    /** System property read by PadelAdapter (LocalJar) for the folder of the PaDEL service. */
    private static final String PADEL_FOLDER_PROPERTY = "vega.padel.folder";

    public static void main(String args[]) throws Exception {

        // Local folders first, before anything can initialize log4j or start the PaDEL service: both read their
        // folder from a system property, set here from the single VEGA root
        System.setProperty(LOG_FOLDER_PROPERTY, VegaFolders.ensure(VegaFolder.LOGS).toString());
        if (System.getProperty(PADEL_FOLDER_PROPERTY) == null) {
            System.setProperty(PADEL_FOLDER_PROPERTY, VegaFolders.get(VegaFolder.PADEL).toString());
        }

        // to avoid blurring of images in labels
        System.setProperty("sun.java2d.uiScale", "1.0");

        // The arguments are only read here: applying some of them touches classes that log, and log4j must not be
        // initialized before its level is known
        boolean adFromTrainingOnly = false;
        boolean selectAll = false;
        boolean printModelList = false;
        boolean uninstall = false;
        for (String curArg : args) {
            if (curArg.equalsIgnoreCase("-adtrain"))
                adFromTrainingOnly = true;   // don't recall why we made this option...
            if (curArg.equalsIgnoreCase("-all"))
                selectAll = true;
            if (curArg.equalsIgnoreCase("-print"))
                printModelList = true;
            if (curArg.equalsIgnoreCase("-uninstall"))
                uninstall = true;
        }

        // Settings of the user (vega.cfg in the root): the command line wins over the file. An uninstallation does
        // not create the file.
        VegaSettings settings = VegaSettings.load(!uninstall);
        System.setProperty(VegaSettings.LOG_LEVEL_PROPERTY, settings.getLogLevel());

        // From here on log4j may start
        if (adFromTrainingOnly)
            ADCheckIndices.setOnlyFromTraining(true);
        VegaVersion.SET_ALL_CB_SELECTED = selectAll || settings.isSelectAllModels();
        VegaVersion.PRINT_MODEL_LIST_TO_STDOUT = printModelList;
        VegaVersion.UNINSTALL_VEGA = uninstall;

        // Run GUI
        FrameMain.launch();

    }

}
