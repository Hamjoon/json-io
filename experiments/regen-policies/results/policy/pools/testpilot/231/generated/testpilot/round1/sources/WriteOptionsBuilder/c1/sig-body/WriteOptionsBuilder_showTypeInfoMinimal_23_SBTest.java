package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_23_SBTest {

    @Test
    public void testShowTypeInfoMinimal() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoMinimal();

        // Use reflection to obtain the private 'options' field from the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("WriteOptions instance should not be null", optionsObj);

        // Use reflection again to read the 'showTypeInfo' field from the WriteOptions instance
        Field showTypeInfoField = optionsObj.getClass().getDeclaredField("showTypeInfo");
        showTypeInfoField.setAccessible(true);
        Object showTypeInfoValue = showTypeInfoField.get(optionsObj);

        // Assert: the value must be WriteOptions.ShowType.MINIMAL
        assertEquals("showTypeInfo should be set to MINIMAL",
                WriteOptions.ShowType.MINIMAL, showTypeInfoValue);
    }
}
