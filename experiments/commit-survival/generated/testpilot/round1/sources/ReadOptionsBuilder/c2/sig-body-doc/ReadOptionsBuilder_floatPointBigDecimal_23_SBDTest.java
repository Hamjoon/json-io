package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class ReadOptionsBuilder_floatPointBigDecimal_23_SBDTest {

    @Test
    public void testFloatPointBigDecimal() throws Exception {
        // Build a ReadOptions instance with the floatPointBigDecimal flag enabled
        ReadOptions options = new ReadOptionsBuilder()
                .floatPointBigDecimal()
                .build();

        // Access the internal 'decimalType' field via reflection (covers both public getter or private field)
        Field decimalField = ReadOptions.class.getDeclaredField("decimalType");
        decimalField.setAccessible(true);
        Object decimalValue = decimalField.get(options);

        // Verify that the decimal type is set to BIG_DECIMAL
        assertEquals("Decimal type should be BIG_DECIMAL when floatPointBigDecimal() is used",
                ReadOptions.Decimals.BIG_DECIMAL, decimalValue);
    }
}
