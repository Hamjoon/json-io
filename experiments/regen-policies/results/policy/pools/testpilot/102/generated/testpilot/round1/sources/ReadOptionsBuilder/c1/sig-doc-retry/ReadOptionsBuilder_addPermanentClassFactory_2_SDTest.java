package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentClassFactory_2_SDTest {

    /**
     * A simple class that cannot be instantiated via a public no‑arg constructor.
     */
    public static class NoDefaultConstructor {
        public int x;
        private NoDefaultConstructor() { }
    }

    @Test
    public void testAddPermanentClassFactory() {
        // Create a factory that will be called by json‑io when it needs to instantiate NoDefaultConstructor.
        JsonReader.ClassFactory factory = new JsonReader.ClassFactory() {
            // No @Override to stay compatible with all library versions
            public Object newInstance(Map<String, Object> map) {
                NoDefaultConstructor obj = new NoDefaultConstructor();
                // copy the value from the JSON map and add a sentinel offset so we can prove the factory ran
                obj.x = ((Number) map.get("x")).intValue() + 1000;
                return obj;
            }
        };

        // Register the factory permanently.
        ReadOptionsBuilder.addPermanentClassFactory(NoDefaultConstructor.class, factory);

        // JSON that refers to the class by its fully‑qualified name.
        String json = "{\"@type\":\"com.cedarsoftware.io.ReadOptionsBuilder_addPermanentClassFactory_2_SDTest$NoDefaultConstructor\",\"x\":5}";

        // Deserialize using the default JsonReader (which now knows about our permanent factory).
        // Use the overload that accepts ReadOptions to be compatible with newer json‑io versions.
        Object result = JsonReader.jsonToJava(json, new ReadOptionsBuilder().build());

        // Verify that the factory was used and the object was populated correctly.
        assertTrue("Result should be an instance of NoDefaultConstructor", result instanceof NoDefaultConstructor);
        NoDefaultConstructor ndc = (NoDefaultConstructor) result;
        // The factory added 1000 to the original value (5), so we expect 1005.
        assertEquals("Factory should have been invoked and modified the field", 1005, ndc.x);
    }
}
