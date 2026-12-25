package first.lib.logging.motorLogging;

import com.ctre.phoenix6.hardware.TalonFX;

public class LoggedTalon extends LoggedMotor<TalonFX>{

    /**
     * a constructor for a talonfx-controlled logged motor
     * @param name the talonfx motor's name
     * @param motor the talonfx motor's controller
     */
    protected LoggedTalon(String name, TalonFX motor) {
        super(name, motor);
    }

    @Override
    protected MotorLogData getLogData() {
        MotorLogData logData = new MotorLogData(
            motor.getDeviceID(),
            motor.getPosition().getValueAsDouble(),
            motor.getVelocity().getValueAsDouble(),
            motor.getDeviceTemp().getValueAsDouble(),
            motor.getSupplyVoltage().getValueAsDouble(),
            motor.getSupplyCurrent().getValueAsDouble()
        );
        
        return logData;
    }

}
