package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_23_SDTest {

    @Test
    public void testShowTypeInfoMinimal() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable the minimal type‑info setting
        builder.showTypeInfoMinimal();

        // Build the options object that the builder creates
        WriteOptions options = builder.build();

        // Assert – the internal typeInfo field must be set to MINIMAL.
        // The WriteOptions class stores the setting in a private enum field named "typeInfo".
        Field typeInfoField = WriteOptions.class.getDeclaredField("typeInfo");
        typeInfoField.setAccessible(true);
        Object typeInfoValue = typeInfoField.get(options);

        // The enum's name should be "MINIMAL"
        assertNotNull("typeInfo should not be null", typeInfoValue);
        assertEquals("MINIMAL", typeInfoValue.toString());
    }
}
