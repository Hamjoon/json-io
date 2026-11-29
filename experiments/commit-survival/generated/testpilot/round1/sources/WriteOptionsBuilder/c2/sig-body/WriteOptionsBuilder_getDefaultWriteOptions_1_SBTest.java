package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_getDefaultWriteOptions_1_SBTest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default write options twice
        WriteOptions first = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions second = WriteOptionsBuilder.getDefaultWriteOptions();

        // The returned object must never be null
        assertNotNull("Default WriteOptions should not be null", first);

        // The method should return the same instance each time (singleton semantics)
        assertSame("Consecutive calls to getDefaultWriteOptions() must return the same instance",
                first, second);
    }
}
