package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointDouble_23_SBTest {

    @Test
    public void testFloatPointDouble() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: enable double precision for floating‑point numbers and build the options
        ReadOptions options = builder.floatPointDouble().build();

        // Assert: the internal decimalType field must be set to ReadOptions.Decimals.DOUBLE
        Field decimalTypeField = options.getClass().getDeclaredField("decimalType");
        decimalTypeField.setAccessible(true);
        Object decimalTypeValue = decimalTypeField.get(options);

        assertEquals("decimalType should be set to DOUBLE after calling floatPointDouble()",
                ReadOptions.Decimals.DOUBLE, decimalTypeValue);
    }
}
