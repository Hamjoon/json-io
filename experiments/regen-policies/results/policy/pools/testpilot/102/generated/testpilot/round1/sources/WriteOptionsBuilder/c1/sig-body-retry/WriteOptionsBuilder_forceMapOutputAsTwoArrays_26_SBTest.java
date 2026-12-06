package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_forceMapOutputAsTwoArrays_26_SBTest {

    @Test
    public void testForceMapOutputAsTwoArrays() {
        // Verify the default value (should be false)
        WriteOptionsBuilder defaultBuilder = new WriteOptionsBuilder();
        WriteOptions defaultOptions = defaultBuilder.build();
        assertFalse("Default forceMapOutputAsTwoArrays should be false",
                defaultOptions.isForceMapOutputAsTwoArrays());

        // Set the flag to true and verify
        WriteOptionsBuilder trueBuilder = new WriteOptionsBuilder();
        WriteOptions trueOptions = trueBuilder.forceMapOutputAsTwoArrays(true).build();
        assertTrue("forceMapOutputAsTwoArrays should be true after setting true",
                trueOptions.isForceMapOutputAsTwoArrays());

        // Set the flag back to false and verify
        WriteOptionsBuilder falseBuilder = new WriteOptionsBuilder();
        WriteOptions falseOptions = falseBuilder.forceMapOutputAsTwoArrays(false).build();
        assertFalse("forceMapOutputAsTwoArrays should be false after setting false",
                falseOptions.isForceMapOutputAsTwoArrays());
    }
}
