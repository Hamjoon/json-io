package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ReadOptionsBuilder_floatPointBoth_24_SBTest {

    @Test
    public void testFloatPointBoth() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: invoke the method under test and build the options object
        ReadOptions options = builder.floatPointBoth().build();

        // Assert: the internal decimalType field must be set to BOTH
        Field decimalField = ReadOptions.class.getDeclaredField("decimalType");
        decimalField.setAccessible(true);
        Object value = decimalField.get(options);
        assertEquals(ReadOptions.Decimals.BOTH, value);
    }
}
