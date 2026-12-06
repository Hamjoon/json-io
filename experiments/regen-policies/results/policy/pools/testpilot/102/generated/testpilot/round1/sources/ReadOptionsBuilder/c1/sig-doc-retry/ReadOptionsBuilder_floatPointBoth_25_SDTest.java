package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import java.math.BigDecimal;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBoth_25_SDTest {

    @Test
    public void testFloatPointBoth() {
        // Build ReadOptions with floatPointBoth()
        ReadOptions options = new ReadOptionsBuilder()
                .floatPointBoth()
                .build();

        // JSON array containing a "simple" double and a high‑precision number
        String json = "[1.23, 0.123456789123456789]";

        // Deserialize using the options
        Object result = JsonReader.read(json, options);
        assertTrue("Result should be a List", result instanceof List);

        @SuppressWarnings("unchecked")
        List<Object> list = (List<Object>) result;

        // Verify the first element is a Double
        assertEquals(2, list.size());
        assertTrue("First element should be a Double", list.get(0) instanceof Double);
        assertEquals(1.23, ((Double) list.get(0)).doubleValue(), 0.0);

        // Verify the second element is a BigDecimal (precision exceeds double)
        assertTrue("Second element should be a BigDecimal", list.get(1) instanceof BigDecimal);
        BigDecimal bd = (BigDecimal) list.get(1);
        // The string representation should match the original high‑precision value
        assertEquals("0.123456789123456789", bd.toPlainString());
    }
}
