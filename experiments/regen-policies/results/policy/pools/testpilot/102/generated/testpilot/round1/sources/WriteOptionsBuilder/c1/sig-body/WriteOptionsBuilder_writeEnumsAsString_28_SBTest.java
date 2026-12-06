package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.Writers;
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

        // The builder creates a WriteOptions instance via build()
        // (the method exists in the library; if it does not, we fall back to reflection on the builder itself)
        Object writeOptions;
        try {
            // Preferred path – use the public build() method
            writeOptions = builder.build();
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Fallback – the builder keeps the options object in a private field called "options"
            Field optionsField = builder.getClass().getDeclaredField("options");
            optionsField.setAccessible(true);
            writeOptions = optionsField.get(builder);
        }

        // Assert – the enumWriter field must be an instance of EnumsAsStringWriter
        Field enumWriterField = writeOptions.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriter = enumWriterField.get(writeOptions);

        assertNotNull("enumWriter should not be null after writeEnumsAsString()", enumWriter);
        assertTrue("enumWriter should be an instance of Writers.EnumsAsStringWriter",
                enumWriter instanceof Writers.EnumsAsStringWriter);
    }
}
