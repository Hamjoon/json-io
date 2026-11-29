package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Type;
import java.util.List;

/**
 * Fixed test for {@code Resolver#traverseSpecificType(JsonObject)}.
 *
 * The original test failed because {@code Resolver} is abstract and its
 * constructor signature has changed.  This version supplies a concrete
 * subclass that implements the required abstract method and calls the
 * correct super‑constructor.  It also creates the supporting objects
 * ({@code ReadOptions}, {@code ReferenceTracker}, {@code Converter}) that
 * {@code Resolver} now requires.
 */
public class Resolver_traverseSpecificType_6_STest {

    /** Concrete subclass exposing the protected method for testing. */
    private static class TestResolver extends Resolver {
        TestResolver(ReadOptions options, ReferenceTracker tracker, Converter converter) {
            super(options, tracker, converter);
        }

        /** The abstract method required by {@code Resolver}. */
        @Override
        protected Object resolveArray(Type type, List<Object> list) {
            // Not needed for this test – simply return the list unchanged.
            return list;
        }

        /** Public wrapper that forwards to the protected method under test. */
        void callTraverseSpecificType(JsonObject jsonObj) {
            super.traverseSpecificType(jsonObj);
        }
    }

    @Test
    public void testTraverseSpecificType() {
        // -----------------------------------------------------------------
        // Arrange – create the objects required by Resolver's constructor.
        // -----------------------------------------------------------------
        ReadOptions   options   = new ReadOptions();
        ReferenceTracker tracker = new ReferenceTracker();
        Converter     converter = new Converter();

        // A JsonReader instance is not required for the method under test,
        // but creating one demonstrates a realistic environment.
        JsonReader jsonReader = new JsonReader(new ByteArrayInputStream(new byte[0]), options);

        // The Resolver under test.
        TestResolver resolver = new TestResolver(options, tracker, converter);

        // JsonObject containing a @type marker that should be resolved to a Class.
        JsonObject jsonObj = new JsonObject();
        jsonObj.put("@type", "java.lang.String");
        jsonObj.put("value", "hello");

        // -----------------------------------------------------------------
        // Act – invoke the protected method via the public wrapper.
        // -----------------------------------------------------------------
        resolver.callTraverseSpecificType(jsonObj);

        // -----------------------------------------------------------------
        // Assert – the @type entry must now be a Class instance.
        // -----------------------------------------------------------------
        Object typeEntry = jsonObj.get("@type");
        assertThat("The @type entry should be replaced with a Class object",
                typeEntry, Matchers.instanceOf(Class.class));
        assertEquals("The resolved class should be java.lang.String",
                String.class, typeEntry);

        // The other entries must remain untouched.
        assertEquals("hello", jsonObj.get("value"));
    }
}
