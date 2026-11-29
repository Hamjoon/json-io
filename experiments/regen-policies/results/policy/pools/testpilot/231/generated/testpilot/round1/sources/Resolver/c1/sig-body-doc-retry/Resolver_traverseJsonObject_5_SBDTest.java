package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import static org.junit.Assert.*;

public class Resolver_traverseJsonObject_5_SBDTest {

    /** Simple POJO used for the test */
    public static class SimpleBean {
        public int x;
        public String y;

        // default constructor required by json‑io
        public SimpleBean() {}
    }

    @Test
    public void testTraverseJsonObject() throws Exception {
        // JSON that describes a SimpleBean instance
        String json = "{\"@type\":\"" + SimpleBean.class.getName() + "\",\"x\":42,\"y\":\"answer\"}";

        // Parse the JSON into the internal JsonObject representation (no object construction yet)
        JsonReader.JsonObject jsonObj = JsonReader.readJsonObject(json);

        // Create a concrete Resolver – we do not need a MissingFieldHandler or Injector for this simple case
        Resolver resolver = new Resolver(null, (MissingFieldHandler) null, (Injector) null) {
            @Override
            public Object resolve(JsonReader.JsonObject jsonObject) {
                // This method is not used by traverseJsonObject for the simple bean case.
                return null;
            }
        };

        // Invoke the method under test
        Object result = resolver.traverseJsonObject(jsonObj);

        // Verify that the returned object is a SimpleBean with the expected field values
        assertTrue("Result should be an instance of SimpleBean", result instanceof SimpleBean);
        SimpleBean bean = (SimpleBean) result;
        assertEquals("Field x should be deserialized correctly", 42, bean.x);
        assertEquals("Field y should be deserialized correctly", "answer", bean.y);
    }
}
