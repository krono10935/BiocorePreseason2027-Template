package first.lib.logging.motorLogging;

import org.littletonrobotics.junction.Logger;
import org.wpilib.command3.Scheduler;
import org.wpilib.math.geometry.Rotation2d;

/**
 * A Superclass that automatically logs FRC motors using the schedueler
 * LoggedMotor
 * @param <T> The motor type to log
 */
public abstract class LoggedMotor<T> {
    /** the motor controller instance */
    protected final T motor;

    /** the motor's name */
    private final String motorName;

    /** the parent mechanism's logging directory eg 'Logging/Mechanisms/Hood/' */
    private final String mechanismLogDirectory;

    /**
     * the constructor for a generic logged motor
     * @param motorName the motor's name. eg: "Hood Motor"
     * @param mechanismLogDirectory the directory of the motor's owning mechanism, when inside a LoggedMechanism, this is just getLogDirectory(). must end with a '/'
     * @param motor the motor controller's instance. eg: new TalonFX(1, canbus); i just realized you also need a canbus argument in systemcore
     */
    protected LoggedMotor(String motorName, String mechanismLogDirectory, T motor) {
        this.motor = motor;
        this.mechanismLogDirectory = mechanismLogDirectory;
        this.motorName = motorName;

        Scheduler.getDefault().addPeriodic(this::log);
    }

    private String getMotorLogDir() {
        return mechanismLogDirectory + "Motors/" + motorName + "/";
    }

    /**
     * just logs the motor data nicely
     * @param data the logged data
     */
    protected void logMotorData(MotorLogData data) {
        String motorLogDir = getMotorLogDir();
        Logger.recordOutput(motorLogDir + "CanID", data.canID());
        Logger.recordOutput(motorLogDir + "Angle (after conversion)", Rotation2d.fromRotations(data.angle()));
        Logger.recordOutput(motorLogDir + "Speed (RPS, after conversion)", data.speedRPS());
        Logger.recordOutput(motorLogDir + "Temperature (Celsius)", data.temperatureCelsius());
        Logger.recordOutput(motorLogDir + "Voltage", data.voltage());
        Logger.recordOutput(motorLogDir + "Current", data.current());
    }

    /**
     * called periodically
     */
    private void log() {
        logMotorData(getLogData());
    }

    /**
     * gets the data designated to be logged by log()
     * @return a MotorLogData containing information about the motor
     */
    protected abstract MotorLogData getLogData();

    /**
     * A record for describing a motor
     * @param canID the motor's CAN id
     * @param angle the motor's angle
     * @param speedRPS the motor's speed in rotations per second
     * @param temperatureCelsius the motor's temperature in Celsius
     * @param voltage the motor's voltage
     * @param current the motor's flowing current
     */
    protected record MotorLogData(
        int canID,        
        double angle,
        double speedRPS,
        double temperatureCelsius,
        double voltage,
        double current
        ) {
    }
}
