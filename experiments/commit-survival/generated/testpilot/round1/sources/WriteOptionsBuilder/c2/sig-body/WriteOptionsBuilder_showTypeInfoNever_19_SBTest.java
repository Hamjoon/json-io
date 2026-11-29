package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_19_SBTest {

    @Test
    public void testShowTypeInfoNever() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoNever();

        // Use reflection to obtain the private WriteOptions instance held by the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        WriteOptions options = (WriteOptions) optionsField.get(builder);

        // Verify that the showTypeInfo field was set to WriteOptions.ShowType.NEVER
        Field showTypeInfoField = WriteOptions.class.getDeclaredField("showTypeInfo");
        showTypeInfoField.setAccessible(true);
        Object actual = showTypeInfoField.get(options);

        assertEquals("showTypeInfo should be set to NEVER after calling showTypeInfoNever()",
                WriteOptions.ShowType.NEVER, actual);
    }
}
