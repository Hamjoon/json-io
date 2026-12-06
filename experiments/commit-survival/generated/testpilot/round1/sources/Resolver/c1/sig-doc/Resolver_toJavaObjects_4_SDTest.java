package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_toJavaObjects_4_SDTest {

    /** Simple POJO used for the test */
    public static class SimpleBean {
        public String name;
        public int value;

        // No‑arg constructor required by the resolver
        public SimpleBean() {}
    }

    @Test
    public void testToJavaObjects() {
        // JSON that represents a SimpleBean instance (no @type needed because we pass the class explicitly)
        String json = "{\"name\":\"test\",\"value\":42}";

        // Parse the JSON into a JsonObject (the map‑based representation used by Resolver)
        JsonReader reader = new JsonReader();
        Object parsed = reader.read(json);
        assertTrue("Parsed object should be a JsonObject", parsed instanceof JsonObject);
        JsonObject rootObj = (JsonObject) parsed;

        // Resolve the JsonObject back into a typed Java object
        Resolver resolver = new Resolver();
        SimpleBean bean = resolver.toJavaObjects(rootObj, SimpleBean.class);

        // Verify that the fields were correctly populated
        assertNotNull("Resulting bean should not be null", bean);
        assertEquals("Field 'name' should be set", "test", bean.name);
        assertEquals("Field 'value' should be set", 42, bean.value);
    }
}
