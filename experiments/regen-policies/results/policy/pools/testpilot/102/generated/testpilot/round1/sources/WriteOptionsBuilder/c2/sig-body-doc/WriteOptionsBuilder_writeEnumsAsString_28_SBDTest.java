package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_28_SBDTest {

    @Test
    public void testWriteEnumsAsString() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.writeEnumsAsString();

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("WriteOptions instance should not be null", options);

        // Use reflection to obtain the private 'enumWriter' field inside the WriteOptions instance
        Field enumWriterField = options.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriter = enumWriterField.get(options);
        assertNotNull("enumWriter should be set after writeEnumsAsString()", enumWriter);

        // Verify that the enumWriter is an instance of Writers.EnumsAsStringWriter
        Class<?> expectedClass = Class.forName("com.cedarsoftware.io.Writers$EnumsAsStringWriter");
        assertEquals("enumWriter should be an instance of Writers.EnumsAsStringWriter",
                expectedClass, enumWriter.getClass());
    }
}
