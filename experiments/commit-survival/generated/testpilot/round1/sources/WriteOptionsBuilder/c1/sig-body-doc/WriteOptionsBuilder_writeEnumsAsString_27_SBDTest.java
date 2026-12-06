package com.cedarsoftware.io;

import com.cedarsoftware.io.Writers;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_27_SBDTest {

    @Test
    public void testWriteEnumsAsString() throws Exception {
        // Arrange: create a fresh builder (default options may already use EnumsAsStringWriter,
        // but we will first change it to a different writer to prove the method really sets it)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Force a different enum writer (e.g., EnumsAsOrdinalWriter) if such a method exists.
        // If not, we can set the field directly via reflection to a dummy value.
        // Here we simply set it to null to ensure the method changes it.
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Field enumWriterField = options.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        enumWriterField.set(options, null); // clear any existing writer

        // Act: invoke the method under test
        builder.writeEnumsAsString();

        // Assert: the internal enumWriter is now an instance of Writers.EnumsAsStringWriter
        Object writer = enumWriterField.get(options);
        assertNotNull("enumWriter should not be null after writeEnumsAsString()", writer);
        assertEquals("enumWriter should be an instance of Writers.EnumsAsStringWriter",
                Writers.EnumsAsStringWriter.class, writer.getClass());
    }
}
