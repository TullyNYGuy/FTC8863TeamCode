package org.firstinspires.ftc.teamcode.Lib.FTCLib;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class ColorDistanceSwitch implements OpenClosedSwitch {
    private final String name;
    private final ColorSensorUpdatable sensor;
    private final double distance;
    private final DistanceUnit distanceUnit;
    public ColorDistanceSwitch(HardwareMap hardwareMap, Telemetry telemetry, String sensorName, double distance, DistanceUnit distanceUnit) {
        name = sensorName;
        sensor = new ColorSensorUpdatable(hardwareMap, telemetry, sensorName);
        this.distance = distance;
        this.distanceUnit = distanceUnit;
    }

    public ColorDistanceSwitch(ColorSensorUpdatable sensor, double distance, DistanceUnit distanceUnit) {
        name = sensor.getSensorName();
        this.sensor = sensor;
        this.distance = distance;
        this.distanceUnit = distanceUnit;
    }

    @Override
    public String getName() {
        return name;
    }

    public void refreshData() {
        sensor.updateDataDistance();
    }

    @Override
    public OpenClosedState getState() {

        if(sensor.getDistance(distanceUnit) <= distance)
            return OpenClosedState.CLOSED;
        else
            return OpenClosedState.OPEN;
    }

    @Override
    public boolean isOpen() {
        return getState() == OpenClosedState.OPEN;
    }

    @Override
    public boolean isClosed() {
        return getState() == OpenClosedState.CLOSED;
    }

    @Override
    public void turnOn() {
        sensor.turnSensorOn();
    }

    @Override
    public void turnOff() {
      sensor.turnSensorOff();
    }

    @Override
    public boolean isOn() {
        return sensor.isSensorOn();
    }
}
