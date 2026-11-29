package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.util.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonReader_resolveObjects_4_SDTest {

    /** Simple POJO used for deserialization */
    public static class MyBean {
        private String value;

        public MyBean() { }

        public String getValue() {
            return value;
        }

        public void setValue(String value) {
            this.value = value;
        }
    }

    /** Subclass exposing the protected resolveObjects method */
    private static class TestReader extends JsonReader {
        public TestReader() {
            // JsonReader does not have a no‑arg constructor. Use the constructor that
            // accepts an InputStream and a ReadOptions instance.  Both can be null/empty
            // for the purpose of exercising resolveObjects().
            super(null, new ReadOptions());
        }

        @SuppressWarnings("unchecked")
        public <T> T callResolve(JsonObject root, Type type) {
            return super.resolveObjects(root, type);
        }
    }

    @Test
    public void testResolveObjects() {
        // Build a JsonObject that contains the @type information for MyBean
        JsonObject json = new JsonObject();
        json.put("@type", MyBean.class.getName());
        json.put("value", "hello world");

        // Use the TestReader to invoke the protected resolveObjects method
        TestReader reader = new TestReader();
        Object result = reader.callResolve(json, null);   // rootType == null → infer from @type

        // Verify that the result is an instance of MyBean and that the field was populated
        assertTrue("Result should be an instance of MyBean", result instanceof MyBean);
        MyBean bean = (MyBean) result;
        assertEquals("hello world", bean.getValue());

        // -----------------------------------------------------------------
        // Additional check: when a concrete rootType is supplied it overrides
        // the @type annotation.  The JSON still contains the @type for a
        // different class (String), but we ask for MyBean explicitly.
        JsonObject jsonOverride = new JsonObject();
        jsonOverride.put("@type", String.class.getName()); // misleading @type
        jsonOverride.put("value", "override test");

        Object resultOverride = reader.callResolve(jsonOverride, MyBean.class);
        assertTrue("Result should still be an instance of MyBean when rootType is supplied",
                resultOverride instanceof MyBean);
        MyBean beanOverride = (MyBean) resultOverride;
        // The "value" property exists, so it should be set even though @type was wrong
        assertEquals("override test", beanOverride.getValue());
    }
}
