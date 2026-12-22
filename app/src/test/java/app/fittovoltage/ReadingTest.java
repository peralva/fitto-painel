package app.fittovoltage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import org.junit.Test;

public class ReadingTest {

    private static final double DELTA = 1e-9;

    @Test
    public void successConvertsRawToVolts() {
        Reading reading = Reading.success(138);

        assertTrue(reading.ok);
        assertEquals(138, reading.raw);
        assertEquals(13.8, reading.volts, DELTA);
        assertEquals("13.8 V", reading.label());
        assertEquals(VoltageLevel.NORMAL, reading.level());
    }

    @Test
    public void implausibleRawIsReportedAsFailureKeepingRawValue() {
        Reading reading = Reading.success(7);

        assertFalse(reading.ok);
        assertEquals(7, reading.raw);
        assertEquals("-- V", reading.label());
        assertEquals(VoltageLevel.UNKNOWN, reading.level());
        assertNotNull(reading.error);
    }

    @Test
    public void sameDisplayWhenLabelAndLevelMatch() {
        assertTrue(Reading.success(138).sameDisplayAs(Reading.success(1380)));
        assertTrue(Reading.success(1383).sameDisplayAs(Reading.success(1380)));
    }

    @Test
    public void differentDisplayWhenLabelChanges() {
        assertFalse(Reading.success(138).sameDisplayAs(Reading.success(139)));
    }

    @Test
    public void differentDisplayWhenOnlyLevelChanges() {
        Reading low = Reading.success(1176);
        Reading normal = Reading.success(1184);

        assertEquals(low.label(), normal.label());
        assertFalse(low.sameDisplayAs(normal));
    }

    @Test
    public void failuresLookTheSameRegardlessOfMessage() {
        assertTrue(Reading.failure("a").sameDisplayAs(Reading.failure("b")));
        assertTrue(Reading.failure("a").sameDisplayAs(Reading.success(7)));
    }

    @Test
    public void failureDiffersFromSuccess() {
        assertFalse(Reading.failure("a").sameDisplayAs(Reading.success(138)));
        assertFalse(Reading.success(138).sameDisplayAs(Reading.failure("a")));
    }

    @Test
    public void nothingIsTheSameDisplayAsNull() {
        assertFalse(Reading.success(138).sameDisplayAs(null));
    }

    @Test
    public void readReturnsSuccessFromSource() {
        Reading reading = Reading.read(new RawVoltageSource() {
            @Override
            public int readRaw() {
                return 12600;
            }
        });

        assertTrue(reading.ok);
        assertEquals(12.6, reading.volts, DELTA);
    }

    @Test
    public void readConvertsIoExceptionIntoFailure() {
        Reading reading = Reading.read(new RawVoltageSource() {
            @Override
            public int readRaw() throws IOException {
                throw new IOException("Serviço im_mcu_service não encontrado");
            }
        });

        assertFalse(reading.ok);
        assertEquals("Serviço im_mcu_service não encontrado", reading.error);
    }

    @Test
    public void readConvertsRuntimeExceptionIntoFailure() {
        Reading reading = Reading.read(new RawVoltageSource() {
            @Override
            public int readRaw() {
                throw new IllegalStateException("boom");
            }
        });

        assertFalse(reading.ok);
        assertEquals("IllegalStateException: boom", reading.error);
    }
}
