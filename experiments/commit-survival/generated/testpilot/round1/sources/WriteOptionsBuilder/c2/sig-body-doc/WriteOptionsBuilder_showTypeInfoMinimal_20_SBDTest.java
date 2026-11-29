package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_20_SBDTest {

    @Test
    public void testShowTypeInfoMinimal() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        WriteOptionsBuilder returned = builder.showTypeInfoMinimal();

        // Assert: the method returns the same builder (fluent API)
        assertSame("showTypeInfoMinimal should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("The internal WriteOptions instance should not be null", optionsObj);

        // Inspect the 'showTypeInfo' field inside the WriteOptions instance
        Field showTypeInfoField = optionsObj.getClass().getDeclaredField("showTypeInfo");
        showTypeInfoField.setAccessible(true);
        Object showTypeInfoValue = showTypeInfoField.get(optionsObj);

        // Verify that the enum value is set to MINIMAL
        assertEquals("showTypeInfo should be set to MINIMAL",
                WriteOptions.ShowType.MINIMAL, showTypeInfoValue);
    }
}
