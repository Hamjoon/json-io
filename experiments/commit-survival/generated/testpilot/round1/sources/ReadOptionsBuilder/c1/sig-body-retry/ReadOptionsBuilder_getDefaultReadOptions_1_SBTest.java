package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_SBTest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default read options twice
        ReadOptions first = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions second = ReadOptionsBuilder.getDefaultReadOptions();

        // The default options object must never be null
        assertNotNull("Default ReadOptions should not be null", first);

        // The builder is expected to return the same singleton instance each time
        assertSame("Subsequent calls to getDefaultReadOptions() should return the same instance",
                first, second);
    }
}
