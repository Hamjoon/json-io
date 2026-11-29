package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class Resolver_createInstance_12_SDTest {

    /**
     * Minimal concrete implementation of the abstract {@link Resolver} class.
     * Only the abstract methods required for the test are implemented.
     */
    private static class TestResolver extends Resolver {
        TestResolver(JsonReader reader) {
            super(reader);
        }

        @Override
        protected Class<?> resolveClass(String className) throws ClassNotFoundException {
            // Simple resolution using the standard class loader.
            return Class.forName(className);
        }

        @Override
        protected Object resolveObject(Object obj, JsonObject jsonObject) {
            // No special post‑processing required for this test.
            return obj;
        }
    }

    @Test
    public void testCreateInstance() {
        // JsonReader is not used by the createInstance logic we are testing,
        // so a mock is sufficient.
        JsonReader reader = Mockito.mock(JsonReader.class);

        // Use the concrete TestResolver defined above.
        Resolver resolver = new TestResolver(reader);

        // Mock a JsonObject that pretends the JSON contained an explicit @type
        // of java.util.ArrayList and no other payload.
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getClassName()).thenReturn("java.util.ArrayList");
        // In newer versions the type name is accessed via getTypeName(); we return null
        // to indicate that only the class name is present.
        Mockito.when(jsonObj.getTypeName()).thenReturn(null);
        Mockito.when(jsonObj.getItems()).thenReturn(null);
        Mockito.when(jsonObj.getJavaType()).thenReturn(null);

        // Exercise the method under test.
        Object result = resolver.createInstance(jsonObj);

        // Verify that an instance of the requested type was created.
        assertNotNull("Resolver should not return null", result);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
    }
}
