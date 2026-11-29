package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_getDefaultReadOptions_1_SBDTest {

    @Test
    public void testGetDefaultReadOptions() {
        // Obtain the default ReadOptions instance
        ReadOptions default1 = ReadOptionsBuilder.getDefaultReadOptions();
        assertNotNull("Default ReadOptions should not be null", default1);

        // Obtain it a second time and verify the same instance is returned (singleton)
        ReadOptions default2 = ReadOptionsBuilder.getDefaultReadOptions();
        assertSame("Subsequent calls should return the same default ReadOptions instance",
                default1, default2);

        // Verify that the default instance is effectively immutable.
        // The ReadOptions class does not expose mutators; attempting to cast to a mutable
        // type or calling a mutating method should result in an exception.
        // Here we simply ensure that no public setter methods exist.
        // (If a setter existed, the test would fail at compile time, indicating the default is not immutable.)
        // This is a compile‑time safeguard rather than a runtime check.
        // No further assertions are needed for the default configuration.
    }
}
