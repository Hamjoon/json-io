package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link ObjectResolver#traverseFields(JsonObject)}.
 */
public class ObjectResolver_traverseFields_1_SBDTest {

    @Test
    public void testTraverseFields() {
        /* -------------------------------------------------
         *  1.  Prepare a simple target object with a single field.
         * ------------------------------------------------- */
        class Dummy {
            public int x;
        }
        Dummy dummy = new Dummy();

        /* -------------------------------------------------
         *  2.  Mock the infrastructure that ObjectResolver relies on:
         *      - an Injector for the field "x"
         *      - a ReadOptions that returns the injector map and a missing‑field handler
         * ------------------------------------------------- */
        Injector injector = Mockito.mock(Injector.class);

        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("x", injector);
        Mockito.when(readOptions.getDeepInjectorMap(Dummy.class)).thenReturn(injectorMap);

        MissingFieldHandler missingHandler = Mockito.mock(MissingFieldHandler.class);
        Mockito.when(readOptions.getMissingFieldHandler()).thenReturn(missingHandler);

        /* -------------------------------------------------
         *  3.  Mock the other collaborators required by ObjectResolver.
         * ------------------------------------------------- */
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        /* -------------------------------------------------
         *  4.  Create a concrete ObjectResolver using the mocked collaborators.
         * ------------------------------------------------- */
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);
        // Spy so we can verify protected method calls.
        ObjectResolver spyResolver = Mockito.spy(resolver);
        // Ensure the spy still returns our mocked ReadOptions.
        Mockito.doReturn(readOptions).when(spyResolver).getReadOptions();

        /* -------------------------------------------------
         *  5.  Build a JsonObject that represents the JSON we want to
         *      traverse.  It contains:
         *        - a known field "x" with a value (should trigger assignField)
         *        - an unknown field "unknown" (should trigger missing‑field handler)
         * ------------------------------------------------- */
        JsonObject json = new JsonObject();
        json.setTarget(dummy);
        json.put("x", 123);
        json.put("unknown", "ignored");

        /* -------------------------------------------------
         *  6.  Execute the method under test.
         * ------------------------------------------------- */
        spyResolver.traverseFields(json);

        /* -------------------------------------------------
         *  7.  Verify the expected interactions.
         * ------------------------------------------------- */
        // The known field must cause a call to assignField with the correct arguments.
        Mockito.verify(spyResolver).assignField(json, injector, 123);

        // The unknown field must cause a call to the missing‑field handler.
        Mockito.verify(spyResolver).handleMissingField(json, "ignored", "unknown");
    }
}
