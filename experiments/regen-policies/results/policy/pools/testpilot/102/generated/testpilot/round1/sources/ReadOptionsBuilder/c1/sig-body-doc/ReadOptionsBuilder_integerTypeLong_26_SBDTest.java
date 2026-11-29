package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_integerTypeLong_26_SBDTest {

    @Test
    public void testIntegerTypeLong() {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test
        ReadOptionsBuilder returned = builder.integerTypeLong();

        // Assert: the method should return the same builder (fluent API)
        assertSame("integerTypeLong() should return the same builder instance", builder, returned);

        // Build the options and verify the integer type is LONG
        ReadOptions options = builder.build();

        // Prefer using the public accessor if it exists
        try {
            assertEquals("Integer type should be LONG after calling integerTypeLong()",
                    ReadOptions.Integers.LONG, options.getIntegerType());
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Fallback to reflection if the getter is not public
            try {
                java.lang.reflect.Field field = options.getClass().getDeclaredField("integerType");
                field.setAccessible(true);
                Object value = field.get(options);
                assertEquals("Integer type should be LONG after calling integerTypeLong() (reflected)",
                        ReadOptions.Integers.LONG, value);
            } catch (Exception ex) {
                fail("Unable to verify integerType field: " + ex);
            }
        }
    }
}
