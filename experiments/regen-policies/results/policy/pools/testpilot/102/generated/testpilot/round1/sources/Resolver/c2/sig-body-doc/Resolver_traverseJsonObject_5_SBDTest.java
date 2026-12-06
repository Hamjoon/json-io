package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_traverseJsonObject_5_SBDTest {

    /**
     * Simple POJO used for the test.  The fields are public so that json‑io can
     * populate them without needing getters/setters.
     */
    public static class SimpleBean {
        public int value;
    }

    @Test
    public void testTraverseJsonObject() {
        // json‑io uses a special "@type" property to indicate the concrete class.
        // The JSON below represents a SimpleBean with the field "value" set to 42.
        String json = "{\"@type\":\"com.cedarsoftware.io.Resolver_traverseJsonObject_5_SBDTest$SimpleBean\",\"value\":42}";

        // JsonReader.read() internally creates a Resolver and calls
        // Resolver.traverseJsonObject(JsonObject).  By exercising the public
        // read() method we indirectly test the private traversal logic.
        JsonReader reader = new JsonReader();
        Object result = reader.read(json);

        // Verify that the result is an instance of SimpleBean and that the
        // field was correctly populated.
        assertTrue("Result should be an instance of SimpleBean", result instanceof SimpleBean);
        SimpleBean bean = (SimpleBean) result;
        assertEquals("Field 'value' should be populated with 42", 42, bean.value);
    }
}
