package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Type;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link Resolver#toJavaObjects(JsonObject, Type)}.
 */
public class Resolver_toJavaObjects_4_SBTest {

    /** Simple POJO used as the target type for the conversion. */
    public static class Dummy {
        // no fields needed
    }

    @Test
    public void testToJavaObjects() {
        // --------------------------------------------------------------------
        // 1. Verify that a null JsonObject returns null.
        // --------------------------------------------------------------------
        Resolver resolver = new Resolver();
        assertNull("toJavaObjects(null, ...) must return null", resolver.toJavaObjects(null, Dummy.class));

        // --------------------------------------------------------------------
        // 2. Verify normal conversion path (non‑reference, not finished).
        // --------------------------------------------------------------------
        // Mock a JsonObject that looks like a fresh node.
        JsonObject root = mock(JsonObject.class);
        when(root.isReference()).thenReturn(false);
        when(root.isFinished()).thenReturn(false);
        when(root.getTarget()).thenReturn(null);
        when(root.getType()).thenReturn(null);

        // Create a spy of Resolver so we can stub the protected helpers.
        Resolver spyResolver = Mockito.spy(new Resolver());

        // Stub createInstance to return a new Dummy instance.
        Dummy created = new Dummy();
        doReturn(created).when(spyResolver).createInstance(root);

        // Stub traverseJsonObject to simply return the same Dummy instance.
        doReturn(created).when(spyResolver).traverseJsonObject(root);

        // Call the method under test.
        Object result = spyResolver.toJavaObjects(root, Dummy.class);

        // Verify that setType was called with the supplied type.
        verify(root, times(1)).setType((Type) Dummy.class);

        // The returned object must be the Dummy instance we supplied.
        assertSame("Returned instance should be the one created by createInstance/traverseJsonObject",
                created, result);

        // --------------------------------------------------------------------
        // 3. Verify reference handling: a JsonObject that is a reference should
        //    be resolved via the internal reference map.
        // --------------------------------------------------------------------
        // Prepare a referenced JsonObject.
        JsonObject referenced = mock(JsonObject.class);
        when(referenced.isReference()).thenReturn(false);
        when(referenced.isFinished()).thenReturn(true);
        when(referenced.getTarget()).thenReturn("referenced-value");

        // Prepare the root that points to the reference.
        JsonObject refRoot = mock(JsonObject.class);
        when(refRoot.isReference()).thenReturn(true);
        // The Resolver implementation accesses the public field `refId`.
        // We set it via reflection because the field is package‑private.
        try {
            java.lang.reflect.Field refIdField = JsonObject.class.getDeclaredField("refId");
            refIdField.setAccessible(true);
            refIdField.set(refRoot, "ref-1");
        } catch (Exception e) {
            fail("Unable to set refId on mock JsonObject: " + e);
        }

        // Stub getReferences() to return a map containing our referenced object.
        Map<String, JsonObject> refs = new HashMap<>();
        refs.put("ref-1", referenced);
        doReturn(refs).when(spyResolver).getReferences();

        // The reference should be resolved and the target returned.
        Object refResult = spyResolver.toJavaObjects(refRoot, String.class);
        assertEquals("referenced-value", refResult);
    }
}
