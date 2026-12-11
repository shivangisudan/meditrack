package com.airtribe.meditrack.cli;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Command-line switches understood by {@code Main}.
 *
 * <pre>
 *   --loadData            load persisted patients, doctors and appointments on start
 *   --demo                run the scripted demo instead of the interactive menu
 *   --data-dir=&lt;path&gt;    where the CSV and snapshot files live (default: data)
 *   --help                print the usage text
 * </pre>
 */
public final class CliOptions {

    private final boolean loadData;
    private final boolean demo;
    private final boolean save;
    private final boolean help;
    private final Path dataDir;

    private CliOptions(boolean loadData, boolean demo, boolean save, boolean help, Path dataDir) {
        this.loadData = loadData;
        this.demo = demo;
        this.save = save;
        this.help = help;
        this.dataDir = dataDir;
    }

    /**
     * Reads the command-line switches, ignoring anything it does not recognise.
     *
     * @param args the arguments handed to {@code main}
     * @return the parsed options
     */
    public static CliOptions parse(String[] args) {
        boolean loadData = false;
        boolean demo = false;
        boolean save = false;
        boolean help = false;
        Path dataDir = Paths.get("data");
        if (args != null) {
            for (String arg : args) {
                if (arg == null) {
                    continue;
                }
                String value = arg.trim();
                if (value.equals("--loadData")) {
                    loadData = true;
                } else if (value.equals("--demo")) {
                    demo = true;
                } else if (value.equals("--save")) {
                    save = true;
                } else if (value.equals("--help") || value.equals("-h")) {
                    help = true;
                } else if (value.startsWith("--data-dir=")) {
                    dataDir = Paths.get(value.substring("--data-dir=".length()));
                }
            }
        }
        return new CliOptions(loadData, demo, save, help, dataDir);
    }

    /** @return whether {@code --loadData} was passed */
    public boolean loadData() {
        return loadData;
    }

    /** @return whether {@code --demo} was passed */
    public boolean demo() {
        return demo;
    }

    /** @return whether {@code --save} was passed */
    public boolean save() {
        return save;
    }

    /** @return whether {@code --help} was passed */
    public boolean help() {
        return help;
    }

    /** @return the folder given with {@code --data-dir}, or {@code data} */
    public Path dataDir() {
        return dataDir;
    }

    /** @return the usage text printed by {@code --help} */
    public static String usage() {
        return String.join(System.lineSeparator(),
                "MediTrack - clinic and appointment management",
                "",
                "Usage: java -cp out com.airtribe.meditrack.Main [options]",
                "",
                "  --loadData          load persisted data from the data directory on start",
                "  --demo              run the scripted demo instead of the interactive menu",
                "  --save              save all data when the session ends",
                "  --data-dir=<path>   data directory (default: data)",
                "  --help              show this help",
                "",
                "Inside the menu, '9' saves all data and '0' exits.");
    }
}
