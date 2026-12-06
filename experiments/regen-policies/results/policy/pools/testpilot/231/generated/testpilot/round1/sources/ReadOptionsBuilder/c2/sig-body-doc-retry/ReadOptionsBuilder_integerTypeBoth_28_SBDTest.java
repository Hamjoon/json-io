package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_28_SBDTest {

    @Test
    public void testIntegerTypeBoth() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: configure the builder to use BOTH integer types and build the options
        ReadOptions options = builder.integerTypeBoth().build();

        // Assert: the integerType field of the resulting ReadOptions must be BOTH
        assertEquals(
                "integerType should be set to BOTH after calling integerTypeBoth()",
                ReadOptions.Integers.BOTH,
                options.getIntegerType()
        );
    }
}
