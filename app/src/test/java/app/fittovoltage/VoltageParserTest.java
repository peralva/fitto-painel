package app.fittovoltage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class VoltageParserTest {

    private static final double DELTA = 1e-9;

    @Test
    public void detectsTenthsOfVolt() {
        assertEquals(13.8, VoltageParser.toVolts(138), DELTA);
    }

    @Test
    public void detectsHundredthsOfVolt() {
        assertEquals(13.8, VoltageParser.toVolts(1380), DELTA);
    }

    @Test
    public void detectsMillivolts() {
        assertEquals(13.8, VoltageParser.toVolts(13800), DELTA);
    }

    @Test
    public void acceptsBoundariesOfEachUnit() {
        assertEquals(6.0, VoltageParser.toVolts(60), DELTA);
        assertEquals(36.0, VoltageParser.toVolts(360), DELTA);
        assertEquals(6.0, VoltageParser.toVolts(600), DELTA);
        assertEquals(36.0, VoltageParser.toVolts(3600), DELTA);
        assertEquals(6.0, VoltageParser.toVolts(6000), DELTA);
        assertEquals(36.0, VoltageParser.toVolts(36000), DELTA);
    }

    @Test
    public void rejectsValuesBetweenUnitRanges() {
        assertTrue(Double.isNaN(VoltageParser.toVolts(59)));
        assertTrue(Double.isNaN(VoltageParser.toVolts(361)));
        assertTrue(Double.isNaN(VoltageParser.toVolts(599)));
        assertTrue(Double.isNaN(VoltageParser.toVolts(3601)));
        assertTrue(Double.isNaN(VoltageParser.toVolts(5999)));
        assertTrue(Double.isNaN(VoltageParser.toVolts(36001)));
    }

    @Test
    public void rejectsZeroAndNegative() {
        assertTrue(Double.isNaN(VoltageParser.toVolts(0)));
        assertTrue(Double.isNaN(VoltageParser.toVolts(-138)));
    }

    @Test
    public void formatsWithOneDecimalAndDotSeparator() {
        assertEquals("13.8 V", VoltageParser.format(13.8));
        assertEquals("12.0 V", VoltageParser.format(12.0));
        assertEquals("11.5 V", VoltageParser.format(11.46));
    }

    @Test
    public void formatsUnknownAsDashes() {
        assertEquals("-- V", VoltageParser.format(Double.NaN));
    }

    @Test
    public void classifiesLevels() {
        assertEquals(VoltageLevel.UNKNOWN, VoltageParser.levelOf(Double.NaN));
        assertEquals(VoltageLevel.LOW, VoltageParser.levelOf(11.7));
        assertEquals(VoltageLevel.NORMAL, VoltageParser.levelOf(11.8));
        assertEquals(VoltageLevel.NORMAL, VoltageParser.levelOf(13.8));
        assertEquals(VoltageLevel.NORMAL, VoltageParser.levelOf(15.0));
        assertEquals(VoltageLevel.HIGH, VoltageParser.levelOf(15.1));
    }
}
