package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests that {@link WriteOptionsBuilder#writeEnumsAsString()} correctly configures the
 * {@code enumWriter} inside the builder's {@code WriteOptions} to use the
 * {@code Writers.EnumsAsStringWriter}.
 */
public class WriteOptionsBuilder_writeEnumsAsString_27_SBDTest {

    @Test
    public void testWriteEnumsAsString() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable the option to write enums as strings
        builder.writeEnumsAsString();

        // Use reflection to obtain the private 'options' field from the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("WriteOptions instance should not be null", options);

        // From the WriteOptions instance, obtain the private 'enumWriter' field
        Field enumWriterField = options.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriter = enumWriterField.get(options);
        assertNotNull("enumWriter should be set after writeEnumsAsString()", enumWriter);

        // Verify that the writer is the expected inner class of Writers
        String expectedClassName = "com.cedarsoftware.io.Writers$EnumsAsStringWriter";
        assertEquals("enumWriter should be an instance of Writers.EnumsAsStringWriter",
                     expectedClassName,
                     enumWriter.getClass().getName());
    }
}
