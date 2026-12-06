package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_floatPointBigDecimal_24_STest {

    @Test
    public void testFloatPointBigDecimal() throws Exception {
        // JSON containing a floating‑point number
        String json = "[123.45]";

        // Default reading – should produce a Double
        Object defaultResult = JsonReader.jsonToJava(json);
        assertTrue("Default result should be a List", defaultResult instanceof List);
        List<?> defaultList = (List<?>) defaultResult;
        assertEquals("Default list should contain exactly one element", 1, defaultList.size());
        assertTrue("Default element should be a Double", defaultList.get(0) instanceof Double);
        assertEquals("Default value should match", 123.45, ((Double) defaultList.get(0)).doubleValue(), 0.0);

        // Reading with floatPointBigDecimal() enabled – should produce a BigDecimal
        ReadOptions options = new ReadOptionsBuilder()
                .floatPointBigDecimal()
                .build();

        Object bigDecimalResult = JsonReader.jsonToJava(json, options);
        assertTrue("Result with floatPointBigDecimal should be a List", bigDecimalResult instanceof List);
        List<?> bigDecimalList = (List<?>) bigDecimalResult;
        assertEquals("List should contain exactly one element", 1, bigDecimalList.size());
        assertTrue("Element should be a BigDecimal", bigDecimalList.get(0) instanceof BigDecimal);

        BigDecimal bd = (BigDecimal) bigDecimalList.get(0);
        assertEquals("BigDecimal value should be equal to the JSON number",
                new BigDecimal("123.45"), bd);
    }
}
