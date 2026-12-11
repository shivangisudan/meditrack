package com.airtribe.meditrack;

import com.airtribe.meditrack.cli.CliOptions;
import com.airtribe.meditrack.cli.ClinicApplication;
import com.airtribe.meditrack.cli.ConsoleMenu;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.DoctorNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.exception.PatientNotFoundException;
import com.airtribe.meditrack.exception.SlotUnavailableException;

/**
 * Entry point of the MediTrack console application and the menu-driven console UI.
 *
 * <p>The main menu loop lives here: {@link #runMenu(ConsoleMenu)} prints the options,
 * reads one choice and dispatches it. The actions themselves are implemented in
 * {@link ConsoleMenu}, which keeps this class small enough to read in one screen.</p>
 *
 * <p>Run with {@code --demo} for a scripted walkthrough, or with no arguments for the
 * interactive menu. {@code --loadData} restores the CSV files written by an earlier
 * session.</p>
 */
public final class Main {

    private Main() {
    }

    /**
     * Starts the application.
     *
     * @param args command-line switches, see {@link CliOptions#usage()}
     */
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
        ConsoleMenu menu = new ConsoleMenu(app);
        if (options.demo()) {
            menu.runDemo();
        } else {
            runMenu(menu);
        }
        if (options.save()) {
            app.saveAll();
            System.out.println("Saved to " + options.dataDir().toAbsolutePath());
        }
        app.shutdown();
    }

    /**
     * The menu-driven console UI: show the menu, read one choice, run it, repeat
     * until the user picks 0. Every domain error the services raise is caught here
     * and printed as one line, so a bad input never ends the session.
     *
     * @param menu the actions bound to this clinic session
     */
    static void runMenu(ConsoleMenu menu) {
        boolean running = true;
        while (running) {
            menu.printMenu();
            String choice = menu.prompt("Choose an option");
            try {
                switch (choice) {
                    case "1":
                        menu.listDoctors();
                        break;
                    case "2":
                        menu.listPatients();
                        break;
                    case "3":
                        menu.registerPatient();
                        break;
                    case "4":
                        menu.registerDoctor();
                        break;
                    case "5":
                        menu.bookAppointment();
                        break;
                    case "6":
                        menu.viewAppointments();
                        break;
                    case "7":
                        menu.cancelAppointment();
                        break;
                    case "8":
                        menu.generateBill();
                        break;
                    case "9":
                        menu.showAnalytics();
                        break;
                    case "10":
                        menu.recommendDoctor();
                        break;
                    case "11":
                        menu.saveAll();
                        break;
                    case "0":
                        running = false;
                        System.out.println("Goodbye.");
                        break;
                    default:
                        System.out.println("Unknown option: " + choice);
                }
            } catch (InvalidDataException | PatientNotFoundException | DoctorNotFoundException
                     | AppointmentNotFoundException | SlotUnavailableException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }
}
