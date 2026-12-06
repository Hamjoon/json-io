package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.JsonClassReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_18_SDTest {

    /** Simple POJO used for the custom‑reader test. */
    public static class TestBean {
        public int x;
    }

    @Test
    public void testAddCustomReaderClass() {
        // Build a ReadOptionsBuilder and register a custom reader for TestBean.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        JsonClassReader customReader = (reader, json, target) -> {
            // The custom reader completely ignores the JSON and returns a bean with x = 42.
            TestBean bean = new TestBean();
            bean.x = 42;
            return bean;
        };
        builder.addCustomReaderClass(TestBean.class, customReader);
        ReadOptions options = builder.build();

        // Use JsonReader with the options to deserialize a JSON string that would normally set x = 1.
        String json = "{\"x\":1}";
        Object result = JsonReader.jsonToJava(json, options);

        // Verify that the result is a TestBean and that the custom reader was invoked (x == 42).
        assertTrue("Result should be an instance of TestBean", result instanceof TestBean);
        TestBean bean = (TestBean) result;
        assertEquals("Custom reader should have set x to 42", 42, bean.x);
    }
}
