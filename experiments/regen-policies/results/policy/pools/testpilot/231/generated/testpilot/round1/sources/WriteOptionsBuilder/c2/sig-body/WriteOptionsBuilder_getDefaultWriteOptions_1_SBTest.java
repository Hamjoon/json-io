package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_getDefaultWriteOptions_1_SBTest {

    @Test
    public void testGetDefaultWriteOptions() {
        // Obtain the default WriteOptions twice
        WriteOptions first = WriteOptionsBuilder.getDefaultWriteOptions();
        WriteOptions second = WriteOptionsBuilder.getDefaultWriteOptions();

        // The returned object should never be null
        assertNotNull("Default WriteOptions should not be null", first);

        // The default instance should be a singleton – the same reference each call
        assertSame("Subsequent calls to getDefaultWriteOptions should return the same instance",
                first, second);
    }
}
