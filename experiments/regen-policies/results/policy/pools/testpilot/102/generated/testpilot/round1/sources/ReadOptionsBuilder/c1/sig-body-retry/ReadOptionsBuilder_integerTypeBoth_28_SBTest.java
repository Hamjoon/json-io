package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_28_SBTest {

    @Test
    public void testIntegerTypeBoth() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: set the integer type to BOTH and build the options object
        ReadOptions options = builder.integerTypeBoth().build();

        // Assert: the integerType field should be set to BOTH
        assertNotNull("ReadOptions should not be null", options);
        assertEquals("Integer type should be BOTH after calling integerTypeBoth()",
                ReadOptions.Integers.BOTH, options.getIntegerType());
    }
}
