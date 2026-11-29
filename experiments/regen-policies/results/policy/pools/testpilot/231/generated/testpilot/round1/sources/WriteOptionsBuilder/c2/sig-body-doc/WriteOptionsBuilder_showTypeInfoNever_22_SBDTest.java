package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_showTypeInfoNever_22_SBDTest {

    @Test
    public void testShowTypeInfoNever() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: configure the builder to never show type information and build the options
        WriteOptions options = builder.showTypeInfoNever().build();

        // Assert: the resulting WriteOptions must have showTypeInfo set to NEVER
        WriteOptions.ShowType actual;
        try {
            // Most recent versions expose the field directly
            actual = options.showTypeInfo;
        } catch (Throwable t) {
            // Fallback for older/encapsulated versions – use reflection
            java.lang.reflect.Field f = WriteOptions.class.getDeclaredField("showTypeInfo");
            f.setAccessible(true);
            actual = (WriteOptions.ShowType) f.get(options);
        }

        assertEquals(WriteOptions.ShowType.NEVER, actual);
    }
}
