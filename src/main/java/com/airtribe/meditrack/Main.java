package com.airtribe.meditrack;

import com.airtribe.meditrack.cli.CliOptions;
import com.airtribe.meditrack.cli.ClinicApplication;
import com.airtribe.meditrack.cli.ConsoleMenu;

/**
 * Entry point of the MediTrack console application.
 *
 * <p>Run with {@code --demo} for a scripted walkthrough, or with no arguments for
 * the interactive menu. {@code --loadData} restores the CSV files written by an
 * earlier session.</p>
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        CliOptions options = CliOptions.parse(args);
        if (options.help()) {
            System.out.println(CliOptions.usage());
            return;
        }
        ClinicApplication app = new ClinicApplication(options);
        if (options.demo() && !options.loadData()) {
            app.seedDemoData();
        }
        if (options.demo()) {
            new ConsoleMenu(app).runDemo();
        } else {
            new ConsoleMenu(app).run();
        }
        if (options.save()) {
            app.saveAll();
            System.out.println("Saved to " + options.dataDir().toAbsolutePath());
        }
        app.shutdown();
    }
}
