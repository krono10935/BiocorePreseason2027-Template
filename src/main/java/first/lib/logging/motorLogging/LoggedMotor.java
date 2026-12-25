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
    protected final String motorName;

    /**
     * the constructor for a generic logged motor
     * @param motorName the motor's name. eg: "Hood Motor"
     * @param motor the motor controller's instance. eg: new TalonFX(1, canbus); i just realized you also need a canbus argument in systemcore
     */
    protected LoggedMotor(String motorName, T motor) {
        this.motor = motor;
        this.motorName = motorName;

        Scheduler.getDefault().addPeriodic(this::log);
    }

    /**
     * just logs the motor data nicely
     * @param data the logged data
     */
    protected void logMotorData(MotorLogData data) {
        Logger.recordOutput(motorName + "CanID", data.canID());
        Logger.recordOutput(motorName + "Angle (after conversion)", Rotation2d.fromRotations(data.angle()));
        Logger.recordOutput(motorName + "Speed (MPS, after conversion)", data.speedMPS());
        Logger.recordOutput(motorName + "Temperature (Celsius)", data.temperatureCelsius());
        Logger.recordOutput(motorName + "Voltage", data.voltage());
        Logger.recordOutput(motorName + "Current", data.current());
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
     * @param speedMPS the motor's speed in meters per second
     * @param temperatureCelsius the motor's temperature in Celsius
     * @param voltage the motor's voltage
     * @param current the motor's flowing current
     */
    protected record MotorLogData(
        int canID,        
        double angle,
        double speedMPS,
        double temperatureCelsius,
        double voltage,
        double current
        ) {
    }
}
