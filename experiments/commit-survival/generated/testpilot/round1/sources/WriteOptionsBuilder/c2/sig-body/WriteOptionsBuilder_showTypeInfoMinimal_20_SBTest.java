package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests that {@link WriteOptionsBuilder#showTypeInfoMinimal()} correctly configures the
 * {@link WriteOptions} instance to use {@link WriteOptions.ShowType#MINIMAL}.
 */
public class WriteOptionsBuilder_showTypeInfoMinimal_20_SBTest {

    @Test
    public void testShowTypeInfoMinimal() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable minimal type‑info and build the options object
        WriteOptions options = builder.showTypeInfoMinimal().build();

        // Assert: the internal showTypeInfo field must be MINIMAL
        // The field is package‑private in the library, so we use reflection to read it.
        Field showTypeInfoField = WriteOptions.class.getDeclaredField("showTypeInfo");
        showTypeInfoField.setAccessible(true);
        Object value = showTypeInfoField.get(options);

        assertNotNull("showTypeInfo field should not be null", value);
        assertEquals("showTypeInfo should be set to MINIMAL",
                WriteOptions.ShowType.MINIMAL, value);
    }
}
