package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_24_SBTest {

    @Test
    public void testFloatPointBigDecimal() throws Exception {
        // Build a ReadOptions instance with the floatPointBigDecimal() setting enabled
        ReadOptions options = new ReadOptionsBuilder()
                .floatPointBigDecimal()
                .build();

        // The builder should have set the decimalType to BIG_DECIMAL.
        // Access the (potentially package‑private) field via reflection to avoid
        // depending on the visibility of the field in the production code.
        Field decimalTypeField = ReadOptions.class.getDeclaredField("decimalType");
        decimalTypeField.setAccessible(true);
        Object decimalTypeValue = decimalTypeField.get(options);

        // Verify that the value is the expected enum constant.
        assertEquals("decimalType should be BIG_DECIMAL after calling floatPointBigDecimal()",
                ReadOptions.Decimals.BIG_DECIMAL, decimalTypeValue);
    }
}
