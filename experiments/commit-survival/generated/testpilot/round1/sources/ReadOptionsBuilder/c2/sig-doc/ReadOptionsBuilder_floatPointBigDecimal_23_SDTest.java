package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import java.math.BigDecimal;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_23_SDTest {

    @Test
    public void testFloatPointBigDecimal() {
        // JSON containing a floating‑point number inside an array
        String json = "[123.456]";

        // Build read options that request floating‑point values be returned as BigDecimal
        ReadOptions options = new ReadOptionsBuilder()
                .floatPointBigDecimal()
                .build();

        // Parse the JSON using the configured options
        Object result = JsonReader.jsonToJava(json, options);

        // The result should be a List (the default collection type for JSON arrays)
        assertTrue("Result should be a List", result instanceof List);
        List<?> list = (List<?>) result;

        // The list must contain exactly one element
        assertEquals("List should contain one element", 1, list.size());

        // The element must be a BigDecimal, not a Double or Float
        Object element = list.get(0);
        assertTrue("Element should be a BigDecimal", element instanceof BigDecimal);

        // Verify the numeric value is preserved accurately
        BigDecimal expected = new BigDecimal("123.456");
        assertEquals("BigDecimal value should match the JSON number", expected, element);
    }
}
