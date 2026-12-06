package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_20_SBTest {

    @Test
    public void testShowTypeInfoNever() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: invoke the method under test
        builder.showTypeInfoNever();

        // Access the private 'options' field inside the builder
        java.lang.reflect.Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'showTypeInfo' field inside the WriteOptions instance
        java.lang.reflect.Field showTypeInfoField = options.getClass().getDeclaredField("showTypeInfo");
        showTypeInfoField.setAccessible(true);
        Object showTypeInfoValue = showTypeInfoField.get(options);

        // Assert: the enum value should be WriteOptions.ShowType.NEVER
        assertEquals(WriteOptions.ShowType.NEVER, showTypeInfoValue);
    }
}
