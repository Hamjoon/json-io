package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_SBDTest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default ReadOptions twice
        ReadOptions defaultOptionsFirst = ReadOptionsBuilder.getDefaultReadOptions();
        ReadOptions defaultOptionsSecond = ReadOptionsBuilder.getDefaultReadOptions();

        // The default options should never be null
        assertNotNull("Default ReadOptions should not be null", defaultOptionsFirst);

        // Both calls should return the exact same instance (singleton/unmodifiable)
        assertSame("Multiple calls to getDefaultReadOptions() should return the same instance",
                defaultOptionsFirst, defaultOptionsSecond);
    }
}
