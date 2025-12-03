import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * The Clock class acts as the shared resource between threads.
 * It holds the current formatted time string and manages access to it
 * using synchronized methods to prevent concurrency issues.
 */
class Clock {
    private String currentFormattedTime;

    /**
     * Updates the time variable.
     * Synchronized to ensure thread safety when being written to.
     * @param time The formatted time string.
     */
    public synchronized void setTime(String time) {
        this.currentFormattedTime = time;
    }

    /**
     * Retrieves the current time.
     * Synchronized to ensure the latest value is read from memory.
     * @return The formatted time string.
     */
    public synchronized String getTime() {
        return currentFormattedTime;
    }
}

/**
 * TimeUpdaterTask represents the background thread task.
 * It continuously fetches the system time, formats it, and updates the Clock object.
 * Priority: LOWER (as per instructions)
 */
class TimeUpdaterTask implements Runnable {
    private final Clock clock;
    private final DateTimeFormatter formatter;
    private volatile boolean running = true;

    public TimeUpdaterTask(Clock clock) {
        this.clock = clock;
        // Format required: "HH:mm:ss dd-MM-yyyy"
        this.formatter = DateTimeFormatter.ofPattern("HH:mm:ss dd-MM-yyyy");
    }

    @Override
    public void run() {
        try {
            while (running) {
                // Get current system time
                LocalDateTime now = LocalDateTime.now();
                
                // Update the shared Clock object
                clock.setTime(now.format(formatter));

                // Sleep for 1 second before next update to simulate a clock tick
                Thread.sleep(1000);
            }
        } catch (InterruptedException e) {
            System.out.println("Updater thread interrupted.");
        }
    }
    
    // Method kept for good practice, though not used in infinite loop version
    public void stop() {
        running = false;
    }
}

/**
 * TimeDisplayTask represents the foreground display thread.
 * It continuously reads the time from the Clock object and prints it to the console.
 * Priority: HIGHER (as per instructions)
 */
class TimeDisplayTask implements Runnable {
    private final Clock clock;
    private volatile boolean running = true;

    public TimeDisplayTask(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void run() {
        try {
            while (running) {
                String time = clock.getTime();
                
                if (time != null) {
                    // Using \r to overwrite the previous line for a cleaner clock effect
                    System.out.print("\rCurrent Time: " + time);
                }

                // Sleep briefly to yield CPU
                Thread.sleep(1000); 
            }
        } catch (InterruptedException e) {
            System.out.println("Display thread interrupted.");
        }
    }
    
    // Method kept for good practice, though not used in infinite loop version
    public void stop() {
        running = false;
    }
}

/**
 * Main class to execute the application.
 * Initializes the Clock, Threads, sets priorities, and starts the simulation.
 */
public class SimpleClockApp {

    public static void main(String[] args) {
        System.out.println("--- Starting Simple Clock Application (Press Ctrl+C to stop) ---");

        // 1. Create the shared Clock instance
        Clock sharedClock = new Clock();

        // 2. Create the Runnable tasks
        TimeUpdaterTask updaterTask = new TimeUpdaterTask(sharedClock);
        TimeDisplayTask displayTask = new TimeDisplayTask(sharedClock);

        // 3. Create Threads
        Thread updateThread = new Thread(updaterTask, "Background-Updater-Thread");
        Thread displayThread = new Thread(displayTask, "Console-Display-Thread");

        // 4. Set Thread Priorities
        // Instruction: Display thread > Background updating thread
        updateThread.setPriority(Thread.MIN_PRIORITY); 
        displayThread.setPriority(Thread.MAX_PRIORITY);

        // Displaying thread info for verification
        System.out.println("Thread Created: " + updateThread.getName() + " | Priority: " + updateThread.getPriority());
        System.out.println("Thread Created: " + displayThread.getName() + " | Priority: " + displayThread.getPriority());
        System.out.println("-----------------------------------------");

        // 5. Start Threads
        // Because we removed the sleep/stop logic in main, these threads will run 
        // until the JVM is terminated (e.g. user presses Ctrl+C).
        updateThread.start();
        displayThread.start();
    }
}