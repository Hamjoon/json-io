package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * Tests the {@code ObjectResolver#traverseFields(JsonObject)} method.
 */
public class ObjectResolver_traverseFields_1_SDTest {

    /** Simple POJO used for the test. */
    public static class Simple {
        public int x;
        public String s;
        public Nested n;
    }

    /** Nested POJO used for the test. */
    public static class Nested {
        public double d;
    }

    @Test
    public void testTraverseFields() throws Exception {
        // ----- arrange ---------------------------------------------------------

        // Target objects that will receive the values from the JSON representation
        Simple target = new Simple();
        Nested nestedTarget = new Nested();

        // Build the JsonObject that represents the nested object
        JsonObject nestedJson = new JsonObject();
        nestedJson.put("d", 3.14);
        nestedJson.type = Nested.class;               // tell the resolver the expected type

        // Build the JsonObject that represents the root object
        JsonObject rootJson = new JsonObject();
        rootJson.put("x", 42);
        rootJson.put("s", "hello");
        rootJson.put("n", nestedJson);                // nested JsonObject as a field value
        rootJson.type = Simple.class;                 // expected type for the root
        rootJson.setValue(target);                    // the actual Java instance to populate

        // Mock a JsonReader – the resolver will delegate to it for nested objects
        JsonReader mockReader = mock(JsonReader.class);
        when(mockReader.readObject(eq(Nested.class))).thenReturn(nestedTarget);

        // Mock ReadOptions (not used in this test) and create a reference map
        ReadOptions mockOptions = mock(ReadOptions.class);
        Map<Object, Object> referenceMap = new IdentityHashMap<>();

        // Create the ObjectResolver with the mocked JsonReader
        ObjectResolver resolver = new ObjectResolver(mockOptions, mockReader, referenceMap);

        // ----- act -------------------------------------------------------------

        resolver.traverseFields(rootJson);

        // ----- assert ----------------------------------------------------------

        // Primitive and String fields must be copied directly
        assertEquals(42, target.x);
        assertEquals("hello", target.s);

        // The nested field must be set to the instance returned by the mock JsonReader
        assertSame(nestedTarget, target.n);
        assertEquals(3.14, target.n.d, 0.0001);

        // Verify that the resolver asked the JsonReader to resolve the nested JsonObject exactly once
        verify(mockReader, times(1)).readObject(eq(Nested.class));
    }
}
