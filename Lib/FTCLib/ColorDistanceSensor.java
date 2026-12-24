package org.firstinspires.ftc.teamcode.Lib.FTCLib;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class ColorDistanceSensor implements Lib.FTCLib.OpenCloseSensor {
    private final ColorSensorUpdatable sensor;
    private final double distance;
    private final DistanceUnit distanceUnit;
    public ColorDistanceSensor(HardwareMap hardwareMap, Telemetry telemetry, String sensorName, double distance, DistanceUnit distanceUnit) {
        sensor = new ColorSensorUpdatable(hardwareMap, telemetry, sensorName);
        this.distance = distance;
        this.distanceUnit = distanceUnit;
    }

    public ColorDistanceSensor(ColorSensorUpdatable sensor, double distance, DistanceUnit distanceUnit) {
        this.sensor = sensor;
        this.distance = distance;
        this.distanceUnit = distanceUnit;
    }

    @Override
    public void updateState() {
        sensor.updateDataDistance();
    }

    @Override
    public OpenCloseState getState() {

        if(sensor.getDistance(distanceUnit) <= distance)
            return OpenCloseState.CLOSED;
        else
            return OpenCloseState.OPEN;
    }

    @Override
    public boolean isOpen() {
        return getState() == OpenCloseState.OPEN;
    }

    @Override
    public boolean isClosed() {
        return getState() == OpenCloseState.CLOSED;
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
