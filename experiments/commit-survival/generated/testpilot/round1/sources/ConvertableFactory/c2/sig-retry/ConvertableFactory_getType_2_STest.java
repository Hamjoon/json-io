package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConvertableFactory_getType_2_STest {

    @Test
    public void testGetType() {
        // Create a concrete ConvertableFactory for String, passing the type to the
        // required constructor.  The abstract methods are implemented minimally
        // because they are not relevant to this test.
        ConvertableFactory<String> factory = new ConvertableFactory<String>(String.class) {
            @Override
            public String createInstance(JsonReader reader, JsonObject jsonObject, Resolver resolver) {
                // Implementation not needed for the getType() test.
                return "";
            }

            @Override
            public void setValue(String instance, String fieldName, Object value) {
                // No‑op for this test.
            }
        };

        // Verify that getType() returns the class that was supplied to the constructor.
        assertEquals("The factory should report String.class as its type",
                     String.class,
                     factory.getType());
    }
}
