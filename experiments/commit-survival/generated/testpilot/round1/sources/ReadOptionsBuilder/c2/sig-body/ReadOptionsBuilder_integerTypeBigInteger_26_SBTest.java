package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_26_SBTest {

    @Test
    public void testIntegerTypeBigInteger() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test and capture the returned builder
        ReadOptionsBuilder returnedBuilder = builder.integerTypeBigInteger();

        // Assert: the method should return the same builder instance (fluent API)
        assertSame("integerTypeBigInteger() should return the same builder instance", builder, returnedBuilder);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Use reflection to read the private 'integerType' field (no public getter guaranteed)
        Field integerTypeField = ReadOptions.class.getDeclaredField("integerType");
        integerTypeField.setAccessible(true);
        Object integerTypeValue = integerTypeField.get(options);

        // Verify that the integer type has been set to BOTH (BigInteger support)
        assertEquals("integerType should be set to BOTH after calling integerTypeBigInteger()",
                ReadOptions.Integers.BOTH, integerTypeValue);
    }
}
