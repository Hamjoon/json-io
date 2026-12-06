package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

/**
 * Tests the protected {@code Resolver#traverseSpecificType(JsonObject)} method.
 * The test creates a concrete subclass that exposes the protected method,
 * supplies a {@code JsonObject} containing a {@code "@type"} entry and verifies
 * that the entry is replaced with the corresponding {@code Class} object.
 */
public class Resolver_traverseSpecificType_6_STest {

    /** Simple subclass exposing the protected method for testing. */
    private static class TestResolver extends Resolver {
        TestResolver(JsonReader reader) {
            super(reader);
        }

        /** Delegates to the protected method under test. */
        void callTraverseSpecificType(JsonObject jsonObj) {
            super.traverseSpecificType(jsonObj);
        }
    }

    @Test
    public void testTraverseSpecificType() {
        // Arrange – a JsonReader that can resolve class names
        JsonReader jsonReader = new JsonReader();

        // The Resolver under test
        TestResolver resolver = new TestResolver(jsonReader);

        // JsonObject containing a @type marker that should be resolved to a Class object
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("@type", "java.lang.String");
        jsonObj.put("value", "hello");

        // Act – invoke the protected method via the public wrapper
        resolver.callTraverseSpecificType(jsonObj);

        // Assert – the @type entry must now be a Class instance representing java.lang.String
        Object typeEntry = jsonObj.get("@type");
        assertThat("The @type entry should be replaced with a Class object",
                typeEntry, Matchers.instanceOf(Class.class));
        assertEquals("The resolved class should be java.lang.String",
                String.class, typeEntry);

        // The other entries must remain untouched
        assertEquals("hello", jsonObj.get("value"));
    }
}
