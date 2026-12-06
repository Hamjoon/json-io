package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_19_SDTest {

    @Test
    public void testShowTypeInfoNever() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – invoke the method under test
        builder.showTypeInfoNever();

        // Assert – the internal enum field must be set to NEVER
        Field typeInfoField = WriteOptionsBuilder.class.getDeclaredField("typeInfo");
        typeInfoField.setAccessible(true);
        Object enumValue = typeInfoField.get(builder);

        // The enum is defined inside WriteOptions as WriteOptions.TypeInfo
        assertNotNull("typeInfo field should not be null", enumValue);
        assertEquals("typeInfo should be set to NEVER",
                WriteOptions.TypeInfo.NEVER, enumValue);
    }
}
