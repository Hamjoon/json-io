package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ReadOptionsBuilder#integerTypeBigInteger()}.
 */
public class ReadOptionsBuilder_integerTypeBigInteger_27_SBTest {

    @Test
    public void testIntegerTypeBigInteger() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test and capture the returned builder
        ReadOptionsBuilder returned = builder.integerTypeBigInteger();

        // Assert: the method returns the same builder (fluent API)
        assertSame("integerTypeBigInteger() should return the same builder instance", builder, returned);

        // Build the ReadOptions instance to inspect its state
        ReadOptions options = builder.build();

        // Verify that the integer type has been set to BOTH (i.e., BigInteger support)
        assertEquals("integerType should be set to BOTH after calling integerTypeBigInteger()",
                ReadOptions.Integers.BOTH, options.getIntegerType());
    }
}
