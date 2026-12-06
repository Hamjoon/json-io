package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.Writers;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_27_SBTest {

    @Test
    public void testWriteEnumsAsString() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable enum‑as‑string writing
        builder.writeEnumsAsString();

        // Use reflection to obtain the private 'options' field from the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("WriteOptions should not be null after configuration", options);

        // From the WriteOptions instance, obtain the private 'enumWriter' field
        Field enumWriterField = options.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriter = enumWriterField.get(options);
        assertNotNull("Enum writer should be set by writeEnumsAsString()", enumWriter);

        // Verify that the writer is the expected EnumsAsStringWriter implementation
        assertEquals("Enum writer should be an instance of Writers.EnumsAsStringWriter",
                Writers.EnumsAsStringWriter.class, enumWriter.getClass());
    }
}
