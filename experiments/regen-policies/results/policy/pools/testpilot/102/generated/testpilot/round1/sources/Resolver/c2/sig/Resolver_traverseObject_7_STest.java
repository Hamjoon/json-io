package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class Resolver_traverseObject_7_STest {

    /**
     * Test that {@link Resolver#traverseObject(JsonObject)} visits each entry in the supplied
     * {@link JsonObject} and invokes {@code resolveValue} for the value of each entry.
     * <p>
     * We achieve this by subclassing {@link Resolver} and overriding {@code resolveValue}
     * to record the values it is asked to resolve.  The protected {@code traverseObject}
     * method is then invoked via reflection.
     */
    @Test
    public void testTraverseObject() throws Exception {
        // Arrange – create a simple JsonObject with two entries.
        JsonObject json = new JsonObject();
        json.put("first", "alpha");
        json.put("second", 42);

        // Create a Resolver subclass that records every value passed to resolveValue().
        class RecordingResolver extends Resolver {
            final List<Object> recordedValues = new ArrayList<>();

            RecordingResolver(JsonReader reader) {
                // The Resolver constructor expects several arguments; we only need the reader.
                super(reader, null, null, null, null);
            }

            @Override
            protected Object resolveValue(Object value) {
                recordedValues.add(value);
                // Return the value unchanged – the real Resolver would possibly replace it.
                return value;
            }
        }

        RecordingResolver resolver = new RecordingResolver(new JsonReader());

        // Act – invoke the protected traverseObject method via reflection.
        Method traverse = Resolver.class.getDeclaredMethod("traverseObject", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, json);

        // Assert – both values should have been passed to resolveValue().
        List<Object> expected = new ArrayList<>();
        expected.add("alpha");
        expected.add(42);
        assertEquals("Resolver should have recorded exactly the two values from the JsonObject",
                expected, resolver.recordedValues);
    }
}
