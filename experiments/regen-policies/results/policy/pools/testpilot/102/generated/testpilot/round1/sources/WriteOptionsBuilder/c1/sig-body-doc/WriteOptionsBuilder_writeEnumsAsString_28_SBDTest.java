package com.cedarsoftware.io;

import com.cedarsoftware.io.Writers;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_28_SBDTest {

    @Test
    public void testWriteEnumsAsString() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – invoke the method under test
        builder.writeEnumsAsString();

        // Use reflection to obtain the private WriteOptions instance held by the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object writeOptions = optionsField.get(builder);
        assertNotNull("WriteOptions should not be null after calling writeEnumsAsString()", writeOptions);

        // Use reflection again to read the enumWriter field from WriteOptions
        Field enumWriterField = writeOptions.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriter = enumWriterField.get(writeOptions);
        assertNotNull("enumWriter should be set by writeEnumsAsString()", enumWriter);

        // Verify that the writer is the expected EnumsAsStringWriter implementation
        assertEquals("enumWriter should be an instance of Writers.EnumsAsStringWriter",
                Writers.EnumsAsStringWriter.class, enumWriter.getClass());
    }
}
