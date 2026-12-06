package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#showTypeInfoAlways()}.
 */
public class WriteOptionsBuilder_showTypeInfoAlways_18_SBDTest {

    @Test
    public void testShowTypeInfoAlways() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoAlways();

        // Assert: the internal WriteOptions instance must have its showTypeInfo set to ALWAYS
        // The builder holds a private field named "options" of type WriteOptions.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("WriteOptions instance should not be null", optionsObj);
        assertTrue("Options object should be of type WriteOptions", optionsObj instanceof WriteOptions);

        // The WriteOptions class has a private field "showTypeInfo" of enum type WriteOptions.ShowType.
        Field showTypeField = optionsObj.getClass().getDeclaredField("showTypeInfo");
        showTypeField.setAccessible(true);
        Object showTypeValue = showTypeField.get(optionsObj);

        // Verify that the value is the enum constant ALWAYS.
        assertEquals("showTypeInfo should be set to ALWAYS",
                WriteOptions.ShowType.ALWAYS, showTypeValue);
    }
}
