package insilico.vega.gui.resources;

import insilico.core.tools.utils.VegaFolders;
import insilico.core.tools.utils.VegaFolders.VegaFile;

import java.io.IOException;
import java.io.Reader;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.TreeSet;

/**
 * Settings chosen by the user, kept in {@link VegaFile#SETTINGS} ({@code vega.cfg}) in the VEGA root folder.
 * <p>
 * The file is in Java properties format. It is created with the defaults, each with a comment, the first time VEGA
 * starts. Command-line options and {@code -D} system properties override it. The root folder itself cannot be set
 * here, since the file lives in it: it is moved only with {@code -Dvega.home} or the {@code VEGA_HOME} variable.
 * <p>
 * This class is used by the launcher before log4j is configured, since the log level comes from here: it must not
 * log. Problems found while reading are kept in {@link #getWarnings()}, which the application logs once log4j is up.
 */
public final class VegaSettings {

    /** Whether to use the Python models. */
    public enum PythonModels {
        /** Ask whether to install conda when no Python environment is available. */
        ASK,
        /** Use them, installing conda without asking when needed. */
        YES,
        /** Never use them. */
        NO
    }

    /** Key of the use of the Python models. */
    public static final String KEY_PYTHON_MODELS = "python.models";
    /** Key of the level of the VEGA messages in the log. */
    public static final String KEY_LOG_LEVEL = "log.level";
    /** Key of the selection of all models at start-up. */
    public static final String KEY_SELECT_ALL = "models.select.all";

    /** System property read by log4j2.properties for the level of the VEGA loggers; it also overrides the file. */
    public static final String LOG_LEVEL_PROPERTY = "vega.log.level";

    /** Default of {@link #KEY_LOG_LEVEL}. */
    public static final String DEFAULT_LOG_LEVEL = "INFO";

    /** The levels log4j knows. A level it does not know is not an error for log4j, so it is checked here. */
    private static final List<String> LOG_LEVELS = List.of("OFF", "FATAL", "ERROR", "WARN", "INFO", "DEBUG", "TRACE");

    private static final List<String> KNOWN_KEYS = List.of(KEY_PYTHON_MODELS, KEY_LOG_LEVEL, KEY_SELECT_ALL);

    /** The settings read at start-up. */
    private static VegaSettings current;

    private final Properties values;
    private final List<String> warnings = new ArrayList<>();
    private final PythonModels pythonModels;
    private final String logLevel;
    private final boolean selectAllModels;

    private VegaSettings(Properties values) {
        this.values = values;
        this.pythonModels = parsePythonModels(values.getProperty(KEY_PYTHON_MODELS));
        this.logLevel = parseLogLevel(System.getProperty(LOG_LEVEL_PROPERTY, values.getProperty(KEY_LOG_LEVEL)),
                System.getProperty(LOG_LEVEL_PROPERTY) != null ? "-D" + LOG_LEVEL_PROPERTY : KEY_LOG_LEVEL);
        this.selectAllModels = parseBoolean(values.getProperty(KEY_SELECT_ALL));
    }

    /**
     * Reads the settings file and keeps the result for {@link #current()}. A missing or unreadable file gives the
     * defaults; a value that is not valid gives the default of its key and a warning.
     *
     * @param createIfMissing true to write the file with the defaults when it does not exist
     * @return the settings
     */
    public static synchronized VegaSettings load(boolean createIfMissing) {
        Path file = file();
        Properties values = new Properties();
        List<String> readWarnings = new ArrayList<>();
        boolean exists = Files.isRegularFile(file);
        if (exists) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                values.load(reader);
            } catch (IOException | IllegalArgumentException ex) {
                // load() throws IllegalArgumentException on a malformed \\uXXXX escape
                values.clear();
                readWarnings.add("Settings file " + file + " is unreadable, the defaults are used: " + ex.getMessage());
            }
        }
        VegaSettings settings = new VegaSettings(values);
        settings.warnings.addAll(0, readWarnings);
        if (!exists && createIfMissing) {
            try {
                settings.write();
            } catch (IOException ex) {
                settings.warnings.add("Unable to write the settings file " + file + ": " + ex.getMessage());
            }
        }
        current = settings;
        return settings;
    }

    /**
     * @return the settings read at start-up, read now with the defaults if {@link #load} was not called
     */
    public static synchronized VegaSettings current() {
        return current != null ? current : load(false);
    }

    /** @return the path of the settings file */
    public static Path file() {
        return VegaFolders.get(VegaFile.SETTINGS);
    }

    /** @return whether to use the Python models */
    public PythonModels getPythonModels() {
        return pythonModels;
    }

    /** @return the level of the VEGA messages in the log, always one log4j knows */
    public String getLogLevel() {
        return logLevel;
    }

    /** @return true if all models are selected at start-up */
    public boolean isSelectAllModels() {
        return selectAllModels;
    }

    /** @return the problems found while reading, to be logged once log4j is configured */
    public List<String> getWarnings() {
        return Collections.unmodifiableList(warnings);
    }

    /**
     * Records the choice the user made about the Python models, so that the question is not asked again. Call it only
     * when the user has actually answered: a failure of the Python models is not a choice.
     *
     * @param choice the answer
     * @throws IOException if the file cannot be written
     */
    public static synchronized void savePythonModels(PythonModels choice) throws IOException {
        VegaSettings settings = current();
        settings.values.setProperty(KEY_PYTHON_MODELS, choice.name().toLowerCase(Locale.ROOT));
        settings.write();
    }

    private PythonModels parsePythonModels(String value) {
        if (value == null || value.isBlank()) {
            return PythonModels.ASK;
        }
        try {
            return PythonModels.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            warnings.add("Invalid value '" + value + "' for " + KEY_PYTHON_MODELS + " in " + file()
                    + ": ask, yes or no expected, ask is used");
            return PythonModels.ASK;
        }
    }

    private String parseLogLevel(String value, String source) {
        if (value == null || value.isBlank()) {
            return DEFAULT_LOG_LEVEL;
        }
        String level = value.trim().toUpperCase(Locale.ROOT);
        if (LOG_LEVELS.contains(level)) {
            return level;
        }
        warnings.add("Invalid log level '" + value + "' in " + source + ": one of " + LOG_LEVELS + " expected, "
                + DEFAULT_LOG_LEVEL + " is used");
        return DEFAULT_LOG_LEVEL;
    }

    private boolean parseBoolean(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        String trimmed = value.trim();
        if (trimmed.equalsIgnoreCase("true") || trimmed.equalsIgnoreCase("false")) {
            return Boolean.parseBoolean(trimmed);
        }
        warnings.add("Invalid value '" + value + "' for " + KEY_SELECT_ALL + " in " + file()
                + ": true or false expected, false is used");
        return false;
    }

    /**
     * Writes the file with a comment for each known key. The values written are those of the file, or the defaults,
     * not the overrides of the command line. Keys this version does not know are kept at the end.
     */
    private void write() throws IOException {
        String python = values.getProperty(KEY_PYTHON_MODELS, PythonModels.ASK.name().toLowerCase(Locale.ROOT));
        String level = values.getProperty(KEY_LOG_LEVEL, DEFAULT_LOG_LEVEL);
        String selectAll = values.getProperty(KEY_SELECT_ALL, "false");

        StringBuilder text = new StringBuilder();
        text.append("# VEGA settings, read when VEGA starts. Edit this file while VEGA is closed.\n");
        text.append("# Command-line options override these values.\n");
        text.append('\n');
        text.append("# Python models: ask = ask whether to download and install conda when no Python environment\n");
        text.append("# is available (default); yes = install it without asking; no = never use the Python models.\n");
        text.append("# VEGA writes yes or no here when you answer its question.\n");
        text.append(line(KEY_PYTHON_MODELS, python));
        text.append('\n');
        text.append("# Level of the VEGA messages in logs/vega.log: OFF, FATAL, ERROR, WARN, INFO (default), DEBUG,\n");
        text.append("# TRACE. It can also be set with -D").append(LOG_LEVEL_PROPERTY).append("=<level>.\n");
        text.append(line(KEY_LOG_LEVEL, level));
        text.append('\n');
        text.append("# true = every model is selected when VEGA starts, as with the -all option (default false).\n");
        text.append(line(KEY_SELECT_ALL, selectAll));

        TreeSet<String> others = new TreeSet<>(values.stringPropertyNames());
        others.removeAll(KNOWN_KEYS);
        if (!others.isEmpty()) {
            text.append('\n');
            text.append("# Keys not known by this version of VEGA\n");
            for (String key : others) {
                text.append(line(key, values.getProperty(key)));
            }
        }

        Path file = file();
        Files.createDirectories(file.getParent());
        Path partial = file.resolveSibling(file.getFileName() + ".tmp");
        try (Writer writer = Files.newBufferedWriter(partial, StandardCharsets.UTF_8)) {
            writer.write(text.toString());
        }
        Files.move(partial, file, StandardCopyOption.REPLACE_EXISTING);
    }

    /** @return one line {@code key=value}, escaped as {@link Properties#load} expects */
    private static String line(String key, String value) throws IOException {
        Properties single = new Properties();
        single.setProperty(key, value);
        StringWriter out = new StringWriter();
        single.store(out, null);
        StringBuilder line = new StringBuilder();
        for (String row : out.toString().split("\\R")) {
            if (!row.isEmpty() && !row.startsWith("#")) {
                line.append(row).append('\n');
            }
        }
        return line.toString();
    }
}
