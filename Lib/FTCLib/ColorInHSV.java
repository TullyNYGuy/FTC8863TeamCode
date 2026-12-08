package org.firstinspires.ftc.teamcode.Lib.FTCLib;

/**
 * This class describes a color in Hue, Saturation, and Value (HSV) parameters.
 * More specifically, it defines a range for each parameter; ie each parameter has a lower and an upper limit.
 * This is because changes in lighting or in which sensor is being used can result in a different value for each parameter,
 * even though the same color object is being sensed. So we have to define a range of valid values.
 * When defining a color, you define the range of values for each parameter. If the actual sensor reading falls within
 * the defined range of that parameter, it is more likely that the object being looked at is actually this color. Note that
 * we are talking about probability here. There is no definite yes the object is this color, or no this object is not this color.
 *
 * In addition to defining the ranges for the HSV parameters for this color, it also provides methods for comparing actual readings
 * from a sensor to the ranges defined for this color.
 *
 * If the sensed value for all 3 HSV parameters falls within the defined range for each parameter it is highly likely that the
 * color of the object being looked at is this color.
 *
 * If none of the sensed HSV values fall within the defined ranges, it is not likely that the color of the object being looked
 * at is this color.
 *
 * The above two situations are the easy ones.
 *
 * Practically, due to lighting and errors, all 3 parameters may not fall within the ranges defined for this color. Perhaps only H
 * S fall within the ranges, for example.
 *
 * This class provides a method to return how likely the color of the object being looked at is actually this color. You will have to
 * decide whether or not to actually say that the object being looked at is this color.
 */
public class ColorInHSV {

    //*********************************************************************************************
    //          ENUMERATED TYPES
    //
    // user defined types
    //
    //*********************************************************************************************

    //*********************************************************************************************
    //          PRIVATE DATA FIELDS AND SETTERS and GETTERS
    //
    // can be accessed only by this class, or by using the public
    // getter and setter methods
    //*********************************************************************************************
    public Color name;
    private float hue; // color wheel in 360 degrees
    private float hueLowerLimit;

    public void setHueLowerLimit(float hueLowerLimit) {
        this.hueLowerLimit = hueLowerLimit;
    }

    private float hueUpperLimit;

    public void setHueUpperLimit(float hueUpperLimit) {
        this.hueUpperLimit = hueUpperLimit;
    }

    /**
     * amount of gray; 0 = gray, 1 = primary color
     */
    private float saturation;
    private float saturationLowerLimit;

    public void setSaturationLowerLimit(float saturationLowerLimit) {
        this.saturationLowerLimit = saturationLowerLimit;
    }

    private float saturationUpperLimit;

    public void setSaturationUpperLimit(float saturationUpperLimit) {
        this.saturationUpperLimit = saturationUpperLimit;
    }

    /**
     * brightness; 0 = black, 1 = white
     */
    private float value;
    private float valueLowerLimit;

    public void setValueLowerLimit(float valueLowerLimit) {
        this.valueLowerLimit = valueLowerLimit;
    }

    private float valueUpperLimit;

    public void setValueUpperLimit(float valueUpperLimit) {
        this.valueUpperLimit = valueUpperLimit;
    }

    //*********************************************************************************************
    //          Constructors
    //
    // the function that builds the class when an object is created
    // from it
    //*********************************************************************************************
    public ColorInHSV(Color name, float hueLowerLimit, float hueUpperLimit) {
        this.name = name;
        this.hueLowerLimit = hueLowerLimit;
        this.hueUpperLimit = hueUpperLimit;
    }

    public ColorInHSV(Color name,
                      float hueLowerLimit, float hueUpperLimit,
                      float saturationLowerLimit, float saturationUpperLimit,
                      float valueLowerLimit, float valueUpperLimit) {
        this.name = name;
        this.hueLowerLimit = hueLowerLimit;
        this.hueUpperLimit = hueUpperLimit;
        this.saturationLowerLimit = saturationLowerLimit;
        this.saturationUpperLimit = saturationUpperLimit;
        this.valueLowerLimit = valueLowerLimit;
        this.valueUpperLimit = valueUpperLimit;
    }

    //*********************************************************************************************
    //          Helper Methods
    //
    // methods that aid or support the major functions in the class
    //*********************************************************************************************

    //*********************************************************************************************
    //          MAJOR METHODS
    //
    // public methods that give the class its functionality
    //*********************************************************************************************

    /**
     * Given a set of HSV values, uses hue to determine if the object being viewed is this color.
     * @param hsvValues
     * @return true if is this color, false if not
     */
    public boolean isColorUsingHue(float[] hsvValues) {
        float hue = hsvValues[0];
        float saturation = hsvValues[1];
        float value = hsvValues[2];

        if(hue > hueLowerLimit && hue <= hueUpperLimit) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * Returns a number 0-3 that says how many of the HSV color ranges were matched.
     * 0 - the HSV values did not fall within the hue saturation or value ranges. The values are
     *     not likely to be this color.
     * 1 - the HSV values fell within 1 of the 3 ranges
     * 2 - the HSV values fell within 2 of the 3 ranges
     * 3 - the HSV values fell within 3 of the 3 ranges. The values are likely to be this color.
     * @param hsvValues
     * @return
     */
    public int howLikelyIsColor(float[] hsvValues) {
        float hue = hsvValues[0];
        float saturation = hsvValues[1];
        float value = hsvValues[2];
        int numberRangesMatched = 0;

        if(hue > hueLowerLimit && hue <= hueUpperLimit) {
            numberRangesMatched++;
        }
        if(saturation > saturationLowerLimit && saturation <= saturationUpperLimit) {
            numberRangesMatched++;
        }
        if(value > valueLowerLimit && value <= valueUpperLimit) {
            numberRangesMatched++;
        }
        return numberRangesMatched;
    }
}
