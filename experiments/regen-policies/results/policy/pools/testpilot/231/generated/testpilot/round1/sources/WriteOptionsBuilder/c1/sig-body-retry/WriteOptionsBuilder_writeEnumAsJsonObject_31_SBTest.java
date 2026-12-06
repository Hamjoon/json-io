package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.DefaultWriteOptions;   // <-- added import
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#writeEnumAsJsonObject(boolean)}.
 */
public class WriteOptionsBuilder_writeEnumAsJsonObject_31_SBTest {

    @Test
    public void testWriteEnumAsJsonObject() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // First call with true – verify that the internal options are set
        // correctly (enumWriter = DefaultWriteOptions.nullWriter,
        // enumPublicFieldsOnly = true)
        // -----------------------------------------------------------------
        builder.writeEnumAsJsonObject(true);

        // Access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("options field should not be null", options);

        // enumWriter
        Field enumWriterField = options.getClass().getDeclaredField("enumWriter");
        enumWriterField.setAccessible(true);
        Object enumWriter = enumWriterField.get(options);
        assertSame("enumWriter should be DefaultWriteOptions.nullWriter",
                DefaultWriteOptions.nullWriter, enumWriter);

        // enumPublicFieldsOnly
        Field enumPublicOnlyField = options.getClass().getDeclaredField("enumPublicFieldsOnly");
        enumPublicOnlyField.setAccessible(true);
        boolean enumPublicOnly = (boolean) enumPublicOnlyField.get(options);
        assertTrue("enumPublicFieldsOnly should be true after writeEnumAsJsonObject(true)", enumPublicOnly);

        // -----------------------------------------------------------------
        // Second call with false – verify that the flag flips while the writer
        // stays the same.
        // -----------------------------------------------------------------
        builder.writeEnumAsJsonObject(false);

        // Re‑read the fields (the same 'options' instance is reused)
        enumWriter = enumWriterField.get(options);
        assertSame("enumWriter should still be DefaultWriteOptions.nullWriter after second call",
                DefaultWriteOptions.nullWriter, enumWriter);

        enumPublicOnly = (boolean) enumPublicOnlyField.get(options);
        assertFalse("enumPublicFieldsOnly should be false after writeEnumAsJsonObject(false)", enumPublicOnly);
    }
}
