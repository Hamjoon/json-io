package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_21_SBTest {

    @Test
    public void testShowTypeInfoMinimal() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoMinimal();

        // Use reflection to obtain the private WriteOptions instance held by the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        WriteOptions options = (WriteOptions) optionsField.get(builder);

        // Assert: the showTypeInfo field must be set to MINIMAL
        // Use the public getter to retrieve the value (the field itself is private)
        assertEquals(
                "showTypeInfo should be set to MINIMAL after calling showTypeInfoMinimal()",
                WriteOptions.ShowType.MINIMAL,
                options.getShowTypeInfo()
        );
    }
}
