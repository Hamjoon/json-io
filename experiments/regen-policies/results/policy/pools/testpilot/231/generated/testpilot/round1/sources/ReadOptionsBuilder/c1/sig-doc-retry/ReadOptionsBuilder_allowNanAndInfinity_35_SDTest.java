package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_allowNanAndInfinity_35_SDTest {

    @Test
    public void testAllowNanAndInfinity() {
        // JSON containing a NaN literal (json‑io supports this token)
        String json = "{\"v\":NaN}";

        // -----------------------------------------------------------------
        // 1) When the option is enabled the NaN value should be read as Double.NaN
        // -----------------------------------------------------------------
        ReadOptions allowOptions = new ReadOptionsBuilder()
                .allowNanAndInfinity(true)
                .build();

        Object allowResult = JsonReader.jsonToJava(json, allowOptions);
        assertTrue("Result should be a Map", allowResult instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> allowMap = (Map<String, Object>) allowResult;
        Object v1 = allowMap.get("v");
        assertTrue("Value should be a Double", v1 instanceof Double);
        assertTrue("Value should be NaN", Double.isNaN((Double) v1));

        // -----------------------------------------------------------------
        // 2) When the option is disabled a JsonIoException must be thrown
        // -----------------------------------------------------------------
        ReadOptions disallowOptions = new ReadOptionsBuilder()
                .allowNanAndInfinity(false)
                .build();

        try {
            JsonReader.jsonToJava(json, disallowOptions);
            fail("Expected JsonIoException when NaN is not allowed");
        } catch (JsonIoException ex) {
            // Expected path – verify that the message mentions NaN or Infinity
            String msg = ex.getMessage();
            assertNotNull("Exception message should not be null", msg);
            assertTrue("Exception message should mention NaN or Infinity",
                    msg.contains("NaN") || msg.contains("Infinity"));
        }
    }
}
