package first.utils;

import java.util.function.BooleanSupplier;
import org.wpilib.command3.Command;
import org.wpilib.command3.Mechanism;
import org.wpilib.command3.Scheduler;
import org.wpilib.command3.Trigger;
import org.wpilib.event.EventLoop;
import org.wpilib.math.filter.Debouncer;
import org.wpilib.units.measure.Time;

public class ResumableTrigger extends Trigger {
    private final Scheduler scheduler;
    private final EventLoop loop;

    public ResumableTrigger(BooleanSupplier condition) {
        this(Scheduler.getDefault(), Scheduler.getDefault().getDefaultEventLoop(), condition);
    }

    public ResumableTrigger(Scheduler scheduler, BooleanSupplier condition) {
        this(scheduler, scheduler.getDefaultEventLoop(), condition);
    }

    public ResumableTrigger(Scheduler scheduler, EventLoop loop, BooleanSupplier condition) {
        super(scheduler, loop, condition);
        this.scheduler = scheduler;
        this.loop = loop;
    }

    /** Wrap any existing WPILib Trigger (e.g. from CommandGamepad). */
    public static ResumableTrigger of(Trigger trigger) {
        return new ResumableTrigger(trigger);
    }

    public static ResumableTrigger of(Scheduler scheduler, EventLoop loop, Trigger trigger) {
        return new ResumableTrigger(scheduler, loop, trigger);
    }

    @Override
    public ResumableTrigger whileTrue(Command command) {
        // Rising edge lets a newly pressed button interrupt whatever is currently running.
        // While held, the gate stays high while this command owns its mechanisms, drops low
        // if another command interrupts it, and flips back high once its mechanisms are free.
        Trigger gate =
                super.risingEdge()
                        .or(
                                () ->
                                        this.getAsBoolean()
                                                && (scheduler.isScheduledOrRunning(command)
                                                || requirementsFree(scheduler, command)));
        gate.whileTrue(command);
        return this;
    }

    @Override
    public ResumableTrigger whileFalse(Command command) {
        this.negate().whileTrue(command);
        return this;
    }

    /** Escape hatch if a specific binding should use stock non-resuming whileTrue(). */
    public ResumableTrigger whileTrueOnce(Command command) {
        super.whileTrue(command);
        return this;
    }

    // Override combinators so chained triggers keep ResumableTrigger's whileTrue/whileFalse
    @Override
    public ResumableTrigger and(BooleanSupplier trigger) {
        return of(scheduler, loop, super.and(trigger));
    }

    @Override
    public ResumableTrigger or(BooleanSupplier trigger) {
        return of(scheduler, loop, super.or(trigger));
    }

    @Override
    public ResumableTrigger negate() {
        return of(scheduler, loop, super.negate());
    }

    @Override
    public ResumableTrigger debounce(Time duration) {
        return of(scheduler, loop, super.debounce(duration));
    }

    @Override
    public ResumableTrigger debounce(Time duration, Debouncer.DebounceType type) {
        return of(scheduler, loop, super.debounce(duration, type));
    }

    @Override
    public ResumableTrigger risingEdge() {
        return of(scheduler, loop, super.risingEdge());
    }

    @Override
    public ResumableTrigger fallingEdge() {
        return of(scheduler, loop, super.fallingEdge());
    }

    @Override
    public ResumableTrigger multiPress(int pressCount, Time duration) {
        return of(scheduler, loop, super.multiPress(pressCount, duration));
    }

    private static boolean requirementsFree(Scheduler scheduler, Command command) {
        for (Mechanism mech : command.requirements()) {
            Command defaultCmd = scheduler.getDefaultCommandFor(mech);

            boolean runningOther =
                    scheduler.getRunningCommandsFor(mech).stream().anyMatch(c -> c != defaultCmd);
            if (runningOther) {
                return false;
            }

            boolean queuedOther =
                    scheduler.getQueuedCommands().stream()
                            .anyMatch(c -> c.requires(mech) && c != defaultCmd);
            if (queuedOther) {
                return false;
            }
        }
        return true;
    }
}