package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.Writers;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_writeEnumsAsString_30_SBTest {

    @Test
    public void testWriteEnumsAsString() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable enum‑as‑string writing
        builder.writeEnumsAsString();

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("The internal options object should not be null", options);

        // Inside the options object, the field that holds the enum writer is called 'enumWriter'
        Field enumWriterField = options.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriter = enumWriterField.get(options);
        assertNotNull("The enumWriter should be set after calling writeEnumsAsString()", enumWriter);

        // Verify that the writer is the expected implementation
        assertEquals("Enum writer should be an instance of Writers.EnumsAsStringWriter",
                Writers.EnumsAsStringWriter.class,
                enumWriter.getClass());
    }
}
