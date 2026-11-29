package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_21_SBTest {

    @Test
    public void testShowTypeInfoAlways() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoAlways();

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        WriteOptions options = (WriteOptions) optionsField.get(builder);

        // Use reflection again to read the private 'showTypeInfo' enum field
        Field showTypeInfoField = WriteOptions.class.getDeclaredField("showTypeInfo");
        showTypeInfoField.setAccessible(true);
        Object actual = showTypeInfoField.get(options);

        // Assert: the enum value must be ALWAYS
        assertEquals(WriteOptions.ShowType.ALWAYS, actual);
    }
}
