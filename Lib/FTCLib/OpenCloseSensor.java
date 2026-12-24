package Lib.FTCLib;



public interface OpenCloseSensor {
    public enum OpenCloseState {
        OPEN,
        CLOSED
    };

    void updateState();
    OpenCloseState getState();
    boolean isOpen();
    boolean isClosed();
    void turnOn();
    void turnOff();
    boolean isOn();
}
