package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_20_SDTest {

    @Test
    public void testShowTypeInfoNever() throws Exception {
        // Arrange – obtain a fresh builder
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();

        // Act – configure the builder to never show type information and build the options
        WriteOptions options = builder.showTypeInfoNever().build();

        // Assert – the resulting WriteOptions must indicate that type info is NEVER.
        // Prefer the public accessor if it exists; otherwise fall back to reflection.
        try {
            // Newer versions expose a getter.
            assertEquals(WriteOptions.TypeInfo.NEVER, options.getTypeInfo());
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Older versions keep the field private; use reflection.
            Field typeInfoField = WriteOptions.class.getDeclaredField("typeInfo");
            typeInfoField.setAccessible(true);
            Object value = typeInfoField.get(options);
            assertEquals(WriteOptions.TypeInfo.NEVER, value);
        }
    }
}
