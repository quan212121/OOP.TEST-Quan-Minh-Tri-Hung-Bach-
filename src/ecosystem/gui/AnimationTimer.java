package ecosystem.gui;

import javax.swing.Timer;

public class AnimationTimer {
    private final Runnable onTick;
    private Timer timer;
    private int ticksPerSecond;

    public AnimationTimer(int ticksPerSecond, Runnable onTick) {
        this.ticksPerSecond = Math.max(1, ticksPerSecond);
        this.onTick = onTick;
        this.timer = new Timer(delayMs(this.ticksPerSecond), e -> this.onTick.run());
    }

    public void start() {
        timer.start();
    }

    public void stop() {
        timer.stop();
    }

    public boolean isRunning() {
        return timer.isRunning();
    }

    public int getTicksPerSecond() {
        return ticksPerSecond;
    }

    public void setTicksPerSecond(int ticksPerSecond) {
        this.ticksPerSecond = Math.max(1, ticksPerSecond);
        timer.setDelay(delayMs(this.ticksPerSecond));
    }

    private static int delayMs(int ticksPerSecond) {
        return Math.max(1, 1000 / Math.max(1, ticksPerSecond));
    }
}
