package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBoth_27_SBTest {

    @Test
    public void testIntegerTypeBoth() {
        // Arrange: create a new builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the integerTypeBoth method
        ReadOptionsBuilder returnedBuilder = builder.integerTypeBoth();

        // Assert: the method should return the same builder instance (fluent API)
        assertSame("integerTypeBoth should return the same builder instance", builder, returnedBuilder);

        // Build the ReadOptions and verify the integer type is set to BOTH
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null after build()", options);
        assertEquals("Integer type should be set to BOTH",
                ReadOptions.Integers.BOTH,
                options.getIntegerType());
    }
}
