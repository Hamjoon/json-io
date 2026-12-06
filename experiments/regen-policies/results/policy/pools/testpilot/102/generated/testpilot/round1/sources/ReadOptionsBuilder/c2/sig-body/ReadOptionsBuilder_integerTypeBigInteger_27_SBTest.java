package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeBigInteger_27_SBTest {

    @Test
    public void testIntegerTypeBigInteger() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        ReadOptionsBuilder returned = builder.integerTypeBigInteger();

        // Assert: the builder returns itself (fluent API)
        assertSame("Method should return the same builder instance", builder, returned);

        // Use reflection to access the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("Options object should not be null", optionsObj);
        assertTrue("Options object should be of type ReadOptions", optionsObj instanceof ReadOptions);

        // Use reflection to read the 'integerType' field inside the ReadOptions instance
        Field integerTypeField = ReadOptions.class.getDeclaredField("integerType");
        integerTypeField.setAccessible(true);
        Object integerTypeValue = integerTypeField.get(optionsObj);

        // Verify that the integer type has been set to BOTH (BigInteger support)
        assertEquals("integerType should be set to BOTH after calling integerTypeBigInteger()",
                ReadOptions.Integers.BOTH, integerTypeValue);
    }
}
