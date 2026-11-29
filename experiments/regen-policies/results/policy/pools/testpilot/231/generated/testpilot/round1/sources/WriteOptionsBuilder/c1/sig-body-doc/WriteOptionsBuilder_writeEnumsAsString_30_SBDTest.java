package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.Writers;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_30_SBDTest {

    private enum TestEnum { ONE, TWO }

    @Test
    public void testWriteEnumsAsString() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act
        builder.writeEnumsAsString();

        // Use reflection to obtain the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("Options object should not be null", options);

        // Use reflection to obtain the private 'enumWriter' field inside the options object
        Field enumWriterField = options.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriter = enumWriterField.get(options);
        assertNotNull("Enum writer should not be null after calling writeEnumsAsString()", enumWriter);

        // Assert that the enum writer is the expected EnumsAsStringWriter implementation
        assertEquals("Enum writer should be an instance of Writers.EnumsAsStringWriter",
                Writers.EnumsAsStringWriter.class,
                enumWriter.getClass());
    }
}
