package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_19_SBTest {

    @Test
    public void testShowTypeInfoAlways() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoAlways();

        // Use reflection to obtain the private WriteOptions instance held by the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        WriteOptions options = (WriteOptions) optionsField.get(builder);

        // The WriteOptions class does not expose a field named "showTypeInfo".
        // Instead, it provides a public getter for the value.
        // Retrieve the value via the getter and verify it is set to ALWAYS.
        WriteOptions.ShowType actual = options.getShowTypeInfo();

        // Assert: the showTypeInfo must be set to WriteOptions.ShowType.ALWAYS
        assertEquals(WriteOptions.ShowType.ALWAYS, actual);
    }
}
