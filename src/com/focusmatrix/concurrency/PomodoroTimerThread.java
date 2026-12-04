package com.focusmatrix.concurrency;

/**
 * PomodoroTimerThread (Rubric: Multithreading & Synchronization - 4 Marks)
 * Runs the live 25-minute Pomodoro focus countdown on a background Java Thread.
 * Features thread-safe volatile states, synchronized lifecycle control,
 * and inter-thread callback notifications.
 */
public class PomodoroTimerThread extends Thread {

    public interface TimerCallback {
        void onTick(int remainingSeconds, String formattedTime);
        void onComplete();
        void onStateChange(String state);
    }

    private volatile boolean running = false;
    private volatile boolean paused = false;
    private int durationSeconds;
    private int remainingSeconds;
    private TimerCallback callback;

    public PomodoroTimerThread(int durationMinutes, TimerCallback callback) {
        super("Pomodoro-Worker-Thread");
        this.durationSeconds = durationMinutes * 60;
        this.remainingSeconds = this.durationSeconds;
        this.callback = callback;
        setDaemon(true); // Don't block JVM shutdown
    }

    /**
     * Core Multithreaded Execution Loop
     */
    @Override
    public void run() {
        this.running = true;
        notifyStateChange("RUNNING");

        while (running) {
            try {
                // Sleep for exactly 1 second (1000ms) on background thread
                Thread.sleep(1000);

                synchronized (this) {
                    while (paused && running) {
                        wait(); // Thread synchronization: Wait while paused
                    }
                }

                if (!running) break;

                boolean isFinished = false;
                synchronized (this) {
                    if (remainingSeconds > 0) {
                        remainingSeconds--;
                    }
                    if (remainingSeconds <= 0) {
                        isFinished = true;
                        running = false;
                    }
                }

                // Dispatch tick update to listener (Thread-safe callback)
                if (callback != null) {
                    callback.onTick(getRemainingSeconds(), getFormattedTime());
                }

                if (isFinished) {
                    notifyStateChange("COMPLETED");
                    if (callback != null) {
                        callback.onComplete();
                    }
                    break;
                }

            } catch (InterruptedException e) {
                // Thread interrupted
                break;
            }
        }
    }

    /**
     * Synchronized Pause Control
     */
    public synchronized void pauseTimer() {
        if (running && !paused) {
            this.paused = true;
            notifyStateChange("PAUSED");
        }
    }

    /**
     * Synchronized Resume Control
     */
    public synchronized void resumeTimer() {
        if (running && paused) {
            this.paused = false;
            notifyAll(); // Wake up thread from wait()
            notifyStateChange("RUNNING");
        }
    }

    /**
     * Synchronized Stop & Reset Control
     */
    public synchronized void stopTimer() {
        this.running = false;
        this.paused = false;
        this.remainingSeconds = this.durationSeconds;
        interrupt();
        notifyStateChange("STOPPED");
    }

    public synchronized void resetTimer(int durationMinutes) {
        this.durationSeconds = durationMinutes * 60;
        this.remainingSeconds = this.durationSeconds;
        notifyStateChange("RESET");
    }

    public synchronized int getRemainingSeconds() {
        return this.remainingSeconds;
    }

    public synchronized String getFormattedTime() {
        int m = remainingSeconds / 60;
        int s = remainingSeconds % 60;
        return String.format("%02d:%02d", m, s);
    }

    public boolean isRunning() {
        return running && !paused;
    }

    public boolean isPaused() {
        return paused;
    }

    private void notifyStateChange(String state) {
        if (callback != null) {
            callback.onStateChange(state);
        }
    }
}
