package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_SBDTest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default ReadOptions twice
        ReadOptions defaultFirst = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions defaultSecond = ReadOptionsBuilder.getDefaultReadOptions();

        // The default instance must never be null
        assertNotNull("Default ReadOptions should not be null", defaultFirst);

        // The same static instance should be returned on each call
        assertSame("Subsequent calls must return the identical default instance",
                defaultFirst, defaultSecond);

        // Build a custom ReadOptions that is guaranteed to be a different instance.
        // Using the builder without any modifications creates a new object each time,
        // which is sufficient for the purpose of this test.
        ReadOptions custom = new ReadOptionsBuilder().build();

        assertNotSame("A custom‑built ReadOptions must not be the same as the default instance",
                defaultFirst, custom);
    }
}
