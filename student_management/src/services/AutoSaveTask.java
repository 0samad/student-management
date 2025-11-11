package services;

public class AutoSaveTask implements Runnable {
    private final StudentManager manager;
    private volatile boolean running = true;

    public AutoSaveTask(StudentManager manager) { this.manager = manager; }

    public void stop() { running = false; }

    @Override
    public void run() {
        while (running) {
            try {
                Thread.sleep(10000); // autosave every 10s
                ((Object) manager).saveToFile();
                System.out.println("[AutoSave] saved students.");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                System.err.println("[AutoSave] failed: " + e.getMessage());
            }
        }
    }
}
