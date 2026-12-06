package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_allowNanAndInfinity_27_SBTest {

    @Test
    public void testAllowNanAndInfinity() {
        // Verify the default value (should be false)
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertFalse("Default allowNanAndInfinity should be false", defaultOptions.allowNanAndInfinity);

        // Set the flag to true and verify
        WriteOptions trueOptions = new WriteOptionsBuilder()
                .allowNanAndInfinity(true)
                .build();
        assertTrue("allowNanAndInfinity should be true when set to true", trueOptions.allowNanAndInfinity);

        // Set the flag explicitly to false and verify
        WriteOptions falseOptions = new WriteOptionsBuilder()
                .allowNanAndInfinity(false)
                .build();
        assertFalse("allowNanAndInfinity should be false when set to false", falseOptions.allowNanAndInfinity);
    }
}
