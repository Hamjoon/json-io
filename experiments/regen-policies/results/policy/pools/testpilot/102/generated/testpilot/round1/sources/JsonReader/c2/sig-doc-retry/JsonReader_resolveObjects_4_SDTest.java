package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class JsonReader_resolveObjects_4_SDTest {

    /** Simple POJO used for the test */
    public static class TestBean {
        private int x;
        private String y;

        public TestBean() { }

        public int getX() { return x; }
        public void setX(int x) { this.x = x; }

        public String getY() { return y; }
        public void setY(String y) { this.y = y; }
    }

    /** Subclass that exposes the protected resolveObjects method */
    private static class ExposedJsonReader extends JsonReader {
        public ExposedJsonReader(String json) {
            // JsonReader now expects a ReadOptions (or Resolver) instance.
            // Build a ReadOptions that wraps a StringReader over the supplied JSON.
            super(new ReadOptions(new StringReader(json)));
        }

        @SuppressWarnings("unchecked")
        public <T> T callResolve(JsonObject rootObj, Type rootType) {
            return super.resolveObjects(rootObj, rootType);
        }
    }

    @Test
    public void testResolveObjects() {
        // Build a JsonObject that represents a TestBean instance.
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("@type", TestBean.class.getName());
        jsonObj.put("x", 42);
        jsonObj.put("y", "answer");

        // Create a JsonReader (the JSON string itself is irrelevant because we call resolveObjects directly)
        ExposedJsonReader reader = new ExposedJsonReader("{}");

        // Resolve without providing an explicit root type – the method should use the @type annotation.
        TestBean bean = reader.callResolve(jsonObj, null);

        // Verify that the returned object is a TestBean with the expected field values.
        assertNotNull("Resolved bean should not be null", bean);
        assertEquals("Field x should be deserialized correctly", 42, bean.getX());
        assertEquals("Field y should be deserialized correctly", "answer", bean.getY());
    }
}
