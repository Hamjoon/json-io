package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_19_SBDTest {

    @Test
    public void testShowTypeInfoNever() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – invoke the method under test and build the options object
        WriteOptions options = builder.showTypeInfoNever().build();

        // Assert – the internal showTypeInfo field must be set to NEVER
        Field field = WriteOptions.class.getDeclaredField("showTypeInfo");
        field.setAccessible(true);
        Object actual = field.get(options);

        assertEquals("showTypeInfo should be set to NEVER",
                WriteOptions.ShowType.NEVER, actual);
    }
}
