package org.firstinspires.ftc.teamcode.Lib.FTCLib;



public interface OpenClosedSwitch {
    public enum OpenClosedState {
        OPEN,
        CLOSED
    };

    String getName();
    void refreshData();
    OpenClosedState getState();
    boolean isOpen();
    boolean isClosed();
    void turnOn();
    void turnOff();
    boolean isOn();
}
