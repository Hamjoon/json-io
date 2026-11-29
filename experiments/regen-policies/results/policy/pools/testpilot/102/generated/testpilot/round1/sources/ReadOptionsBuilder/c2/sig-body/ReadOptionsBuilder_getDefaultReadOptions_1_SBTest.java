package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_SBTest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default ReadOptions instance twice
        ReadOptions first = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions second = ReadOptionsBuilder.getDefaultReadOptions();

        // The default instance should never be null
        assertNotNull("Default ReadOptions should not be null", first);

        // The method should return the same singleton instance on each call
        assertSame("Multiple calls to getDefaultReadOptions() should return the same instance",
                first, second);
    }
}
