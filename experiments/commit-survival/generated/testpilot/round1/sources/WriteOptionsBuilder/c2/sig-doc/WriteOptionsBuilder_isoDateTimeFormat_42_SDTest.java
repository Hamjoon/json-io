package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_isoDateTimeFormat_42_SDTest {

    @Test
    public void testIsoDateTimeFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – invoke the method under test
        builder.isoDateTimeFormat();

        // Assert – the private field that stores the format must contain the ISO pattern
        Field formatField = WriteOptionsBuilder.class.getDeclaredField("dateTimeFormat");
        formatField.setAccessible(true);
        String actualPattern = (String) formatField.get(builder);

        assertEquals("yyyy-MM-dd'T'HH:mm:ss", actualPattern);
    }
}
