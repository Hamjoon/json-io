package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@code prettyPrint(boolean)} method of {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_prettyPrint_21_SDTest {

    @Test
    public void testPrettyPrint() throws Exception {
        // Create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Turn pretty‑print on and verify the resulting WriteOptions reflects this
        builder.prettyPrint(true);
        WriteOptions optsOn = builder.build();
        Field fOn = optsOn.getClass().getDeclaredField("prettyPrint");
        fOn.setAccessible(true);
        assertTrue("prettyPrint should be true when set to true", (boolean) fOn.get(optsOn));

        // Turn pretty‑print off and verify the resulting WriteOptions reflects this
        builder.prettyPrint(false);
        WriteOptions optsOff = builder.build();
        Field fOff = optsOff.getClass().getDeclaredField("prettyPrint");
        fOff.setAccessible(true);
        assertFalse("prettyPrint should be false when set to false", (boolean) fOff.get(optsOff));
    }
}
