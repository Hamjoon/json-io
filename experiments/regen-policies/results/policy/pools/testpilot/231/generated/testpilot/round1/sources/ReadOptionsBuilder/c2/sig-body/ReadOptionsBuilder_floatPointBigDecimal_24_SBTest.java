package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_24_SBTest {

    @Test
    public void testFloatPointBigDecimal() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – enable BigDecimal handling for floating‑point numbers and build the options
        ReadOptions options = builder.floatPointBigDecimal().build();

        // Assert – the internal decimalType field must be set to BIG_DECIMAL
        Field decimalTypeField = ReadOptions.class.getDeclaredField("decimalType");
        decimalTypeField.setAccessible(true);
        Object decimalTypeValue = decimalTypeField.get(options);

        assertEquals("decimalType should be BIG_DECIMAL after calling floatPointBigDecimal()",
                ReadOptions.Decimals.BIG_DECIMAL, decimalTypeValue);
    }
}
