package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_19_STest {

    @Test
    public void testShowTypeInfoAlways() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable always‑show type information and build the options object
        WriteOptions options = builder.showTypeInfoAlways().build();

        // Assert: the resulting WriteOptions instance is not null
        assertNotNull("WriteOptions should not be null", options);

        // The WriteOptions class stores the type‑info setting in a private field named
        // 'typeInfo'. Use reflection to verify its value.
        Field typeInfoField = WriteOptions.class.getDeclaredField("typeInfo");
        typeInfoField.setAccessible(true);
        Object typeInfoValue = typeInfoField.get(options);

        // Verify that the enum constant's name is "ALWAYS"
        assertTrue("typeInfo should be an enum", typeInfoValue instanceof Enum);
        assertEquals("typeInfo should be set to ALWAYS",
                "ALWAYS", ((Enum<?>) typeInfoValue).name());
    }
}
