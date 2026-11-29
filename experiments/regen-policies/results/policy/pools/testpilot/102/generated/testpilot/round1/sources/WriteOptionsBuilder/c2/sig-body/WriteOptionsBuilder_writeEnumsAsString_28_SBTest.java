package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_28_SBTest {

    @Test
    public void testWriteEnumsAsString() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable enum‑as‑string writing
        builder.writeEnumsAsString();

        // Use reflection to obtain the internal WriteOptions instance
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);
        assertNotNull("WriteOptions should not be null after configuration", writeOptions);

        // Use reflection to read the enumWriter field from WriteOptions
        Field enumWriterField = writeOptions.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriter = enumWriterField.get(writeOptions);
        assertNotNull("enumWriter should be set after writeEnumsAsString()", enumWriter);

        // Verify that the writer is the expected EnumsAsStringWriter implementation
        String expectedClassName = Writers.EnumsAsStringWriter.class.getName();
        String actualClassName = enumWriter.getClass().getName();
        assertEquals("enumWriter should be an instance of EnumsAsStringWriter",
                     expectedClassName, actualClassName);
    }
}
