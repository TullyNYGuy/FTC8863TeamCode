package Lib.FTCLib;



public interface OpenClosedSensor {
    public enum OpenClosedState {
        OPEN,
        CLOSED
    };

    void updateState();
    OpenClosedState getState();
    boolean isOpen();
    boolean isClosed();
    void turnOn();
    void turnOff();
    boolean isOn();
}
