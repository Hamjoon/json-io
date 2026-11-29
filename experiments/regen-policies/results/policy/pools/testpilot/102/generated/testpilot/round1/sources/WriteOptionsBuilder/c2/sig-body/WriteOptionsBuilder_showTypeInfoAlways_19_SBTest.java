package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoAlways_19_SBTest {

    @Test
    public void testShowTypeInfoAlways() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: enable the "always" type‑info flag and build the options object
        WriteOptions options = builder.showTypeInfoAlways().build();

        // Assert: the internal showTypeInfo field must be set to ALWAYS
        Field field = WriteOptions.class.getDeclaredField("showTypeInfo");
        field.setAccessible(true);
        WriteOptions.ShowType actual = (WriteOptions.ShowType) field.get(options);
        assertEquals("showTypeInfo should be set to ALWAYS after calling showTypeInfoAlways()",
                WriteOptions.ShowType.ALWAYS, actual);
    }
}
