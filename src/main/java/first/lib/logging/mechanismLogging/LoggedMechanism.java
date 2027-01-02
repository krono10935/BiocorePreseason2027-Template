package first.lib.logging.mechanismLogging;

import java.util.ArrayList;
import java.util.List;

import org.littletonrobotics.junction.Logger;
import org.wpilib.command3.Command;
import org.wpilib.command3.Mechanism;
import org.wpilib.command3.Scheduler;

public abstract class LoggedMechanism implements Mechanism {
    private static final String MECHANISM_LOG_DIR = "Logging/Mechanisms/";
    /** the mechanism's name */
    private final String mechanismName;

    /** a list of the current active commands (created here for less allocations) */
    private final List<String> activeCommandNames = new ArrayList<>();

    /**
     * Constructor for the LoggedMechanism
     * @param mechanismName The name of the mechanism
     */
    public LoggedMechanism(String mechanismName) {
        this.mechanismName = mechanismName;

        Scheduler.getDefault().addPeriodic(this::log);
    }

    /**
     * custom logging for mechanism-specific logic
     */
    protected abstract void customLog();

    protected final String getLogDirectory() {
        return MECHANISM_LOG_DIR + mechanismName + "/";
    }

    /**
     * Mechanism-generic logging (current running commands etc)
     */
    private final void logMechanism() { // TODO: make sure this.getRunningCommands() doesn't take too much time since it creates an ArrayList on each call (50 times per second * amount of mechanisms)
        activeCommandNames.clear();

        for (Command command : this.getRunningCommands()) {
            activeCommandNames.add(command.name());
        }
        
        Command defaultCommand = this.getDefaultCommand();

        Logger.recordOutput(getLogDirectory() + "Default command", defaultCommand != null ? defaultCommand.name() : "No Default Command");
        Logger.recordOutput(getLogDirectory() + "Active commands", activeCommandNames.toArray(String[]::new));
    }

    /**
     * calls both the default commands log and the inputs log
     */
    private final void log() {
        logMechanism();
        customLog();
    }

}
