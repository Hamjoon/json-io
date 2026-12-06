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

        // Act: invoke the method under test
        builder.integerTypeBigInteger();

        // Assert: the internal ReadOptions instance should have integerType set to BOTH
        // The 'options' field inside ReadOptionsBuilder is package‑private, so we access it via reflection
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("ReadOptions instance should not be null", optionsObj);
        assertTrue("ReadOptions instance should be of type ReadOptions", optionsObj instanceof ReadOptions);

        // The integerType field inside ReadOptions is also not public; retrieve it reflectively
        Field integerTypeField = optionsObj.getClass().getDeclaredField("integerType");
        integerTypeField.setAccessible(true);
        Object integerTypeValue = integerTypeField.get(optionsObj);

        // Verify that the value is the enum constant ReadOptions.Integers.BOTH
        assertEquals("integerType should be set to BOTH after calling integerTypeBigInteger()",
                ReadOptions.Integers.BOTH, integerTypeValue);
    }
}
