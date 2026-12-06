package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.Writers;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_30_SBDTest {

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
        assertNotNull("WriteOptionsBuilder should contain a non‑null options instance", options);

        // Use reflection again to obtain the private 'enumWriter' field inside the options object
        Field enumWriterField = options.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriter = enumWriterField.get(options);
        assertNotNull("enumWriter should be set after calling writeEnumsAsString()", enumWriter);

        // Verify that the writer is the expected EnumsAsStringWriter implementation
        assertEquals("enumWriter should be an instance of Writers.EnumsAsStringWriter",
                Writers.EnumsAsStringWriter.class, enumWriter.getClass());
    }
}
