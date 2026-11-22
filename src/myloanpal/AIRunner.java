package myloanpal;

import javax.swing.SwingWorker;

/**
 * Runs a slow task (such as an AI request) in the background so the window
 * does not freeze, then hands the result back to the window.
 */
public class AIRunner {

    /** The slow work to do. */
    public interface Task {
        String run();
    }

    /** What to do with the result, on the window thread. */
    public interface Callback {
        void show(String result);
    }

    public static void run(Task task, Callback callback) {
        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                return task.run();
            }

            @Override
            protected void done() {
                try {
                    callback.show(get());
                } catch (Exception e) {
                    callback.show("Something went wrong: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }
}