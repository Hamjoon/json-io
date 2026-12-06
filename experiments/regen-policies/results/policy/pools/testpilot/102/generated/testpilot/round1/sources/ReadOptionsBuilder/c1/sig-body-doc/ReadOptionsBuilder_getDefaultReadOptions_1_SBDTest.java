package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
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

        // Verify that the default instance is effectively immutable by checking that
        // attempts to modify it via the builder produce a different object.
        // (We do not modify the default directly; we only ensure a new builder yields a distinct object.)
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions custom = builder.withClassLoader(this.getClass().getClassLoader()).build();

        assertNotSame("A custom-built ReadOptions must not be the same as the default instance",
                defaultFirst, custom);
    }
}
