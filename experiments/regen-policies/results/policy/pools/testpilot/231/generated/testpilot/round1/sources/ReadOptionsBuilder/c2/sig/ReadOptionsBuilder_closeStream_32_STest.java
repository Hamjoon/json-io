package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_closeStream_32_STest {

    @Test
    public void testCloseStream() {
        // Verify that closeStream(true) returns the same builder (fluent API)
        ReadOptionsBuilder builderTrue = new ReadOptionsBuilder();
        ReadOptionsBuilder returnedTrue = builderTrue.closeStream(true);
        assertSame("closeStream should return the same builder instance", builderTrue, returnedTrue);

        // Build the options and verify the flag is true
        ReadOptions optionsTrue = builderTrue.build();
        assertTrue("The closeStream flag should be true after calling closeStream(true)", optionsTrue.isCloseStream());

        // Verify that closeStream(false) also returns the same builder
        ReadOptionsBuilder builderFalse = new ReadOptionsBuilder();
        ReadOptionsBuilder returnedFalse = builderFalse.closeStream(false);
        assertSame("closeStream should return the same builder instance", builderFalse, returnedFalse);

        // Build the options and verify the flag is false
        ReadOptions optionsFalse = builderFalse.build();
        assertFalse("The closeStream flag should be false after calling closeStream(false)", optionsFalse.isCloseStream());
    }
}
