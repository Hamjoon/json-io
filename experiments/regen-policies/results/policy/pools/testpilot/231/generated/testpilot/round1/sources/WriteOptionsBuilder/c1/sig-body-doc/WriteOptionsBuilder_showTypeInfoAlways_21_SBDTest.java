package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class WriteOptionsBuilder_showTypeInfoAlways_21_SBDTest {

    @Test
    public void testShowTypeInfoAlways() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoAlways();

        // Use reflection to obtain the private 'options' field from the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        WriteOptions options = (WriteOptions) optionsField.get(builder);

        // Use reflection to read the 'showTypeInfo' field from the WriteOptions instance
        Field showTypeInfoField = WriteOptions.class.getDeclaredField("showTypeInfo");
        showTypeInfoField.setAccessible(true);
        Object showTypeInfoValue = showTypeInfoField.get(options);

        // Assert: the value should be WriteOptions.ShowType.ALWAYS
        assertEquals(WriteOptions.ShowType.ALWAYS, showTypeInfoValue);
    }
}
