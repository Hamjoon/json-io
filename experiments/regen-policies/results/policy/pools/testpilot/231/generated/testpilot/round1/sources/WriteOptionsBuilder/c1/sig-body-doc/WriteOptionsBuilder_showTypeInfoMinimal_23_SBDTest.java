package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoMinimal_23_SBDTest {

    @Test
    public void testShowTypeInfoMinimal() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable minimal type‑info output
        builder.showTypeInfoMinimal();

        // Build the options object that the builder configures
        WriteOptions options = builder.build();

        // Assert: the internal showTypeInfo field must be set to MINIMAL
        Field field = WriteOptions.class.getDeclaredField("showTypeInfo");
        field.setAccessible(true);
        Object actual = field.get(options);

        assertEquals("showTypeInfo should be MINIMAL after calling showTypeInfoMinimal()",
                WriteOptions.ShowType.MINIMAL, actual);
    }
}
