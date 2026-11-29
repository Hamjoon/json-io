package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class Resolver_createInstance_12_SDTest {

    @Test
    public void testCreateInstance() {
        // JsonReader is needed only to satisfy the Resolver constructor.
        // The JSON content itself is irrelevant for this test.
        JsonReader reader = new JsonReader("{}");

        // Resolver is package‑private; the test lives in the same package so we can instantiate it.
        Resolver resolver = new Resolver(reader);

        // Mock a JsonObject that pretends the JSON contained an explicit @type of java.util.ArrayList.
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getClassNameOrTypeName()).thenReturn("java.util.ArrayList");
        // No items – this signals that we are not dealing with a collection payload.
        Mockito.when(jsonObj.getItems()).thenReturn(null);
        // No explicit java type – the resolver should rely on the @type string.
        Mockito.when(jsonObj.getJavaType()).thenReturn(null);

        // Invoke the method under test.
        Object result = resolver.createInstance(jsonObj);

        // Verify that an instance of the requested type was created.
        assertNotNull("Resolver should not return null", result);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
    }
}
