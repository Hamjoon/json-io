package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Fixed test for {@link Resolver#traverseObject(JsonObject)}.
 *
 * The original test failed because {@link Resolver} is abstract and its constructor
 * signature does not match the one used in the test.  This version supplies a concrete
 * subclass that implements all abstract methods and uses the correct constructor
 * signature (ReadOptions, ReferenceTracker, Converter).  The test then invokes the
 * protected {@code traverseObject} method via reflection and verifies that the values
 * from the {@link JsonObject} are passed to {@code resolveValue}.
 */
public class Resolver_traverseObject_7_STest {

    @Test
    public void testTraverseObject() throws Exception {
        // Arrange – create a simple JsonObject with two entries.
        JsonObject json = new JsonObject();
        json.put("first", "alpha");
        json.put("second", 42);

        // Create a Resolver subclass that records every value passed to resolveValue().
        class RecordingResolver extends Resolver {
            final List<Object> recordedValues = new ArrayList<>();

            RecordingResolver() {
                // The Resolver constructor expects (ReadOptions, ReferenceTracker, Converter).
                // Passing nulls is acceptable for this test because the overridden methods
                // do not use them.
                super(null, null, null);
            }

            @Override
            protected Object resolveValue(Object value) {
                recordedValues.add(value);
                // Return the value unchanged – the real Resolver would possibly replace it.
                return value;
            }

            // The Resolver class has a few abstract methods that must be implemented.
            // For the purpose of this test they can simply return the supplied argument.
            @Override
            protected Object resolveArray(Type type, List<Object> list) {
                return list;
            }

            @Override
            protected Object resolveObject(Type type, Map<String, Object> map) {
                return map;
            }
        }

        RecordingResolver resolver = new RecordingResolver();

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
