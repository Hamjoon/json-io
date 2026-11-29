package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;
import sun.misc.Unsafe;

/**
 * Fixed test for {@link Resolver#valueToTarget(JsonObject)}.
 *
 * The original test failed because {@code Resolver} is abstract and cannot be instantiated
 * directly.  This version creates an instance using {@code Unsafe.allocateInstance},
 * which bypasses the abstract‑class restriction while still giving us a real
 * {@code Resolver} object (including its private fields).
 */
public class Resolver_valueToTarget_14_STest {

    @Test
    public void testValueToTarget() throws Exception {
        // ----- arrange ---------------------------------------------------------
        // create a Resolver instance via Unsafe (Resolver is abstract)
        Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Unsafe unsafe = (Unsafe) unsafeField.get(null);
        Resolver resolver = (Resolver) unsafe.allocateInstance(Resolver.class);

        // the object we expect to be resolved
        String expected = "resolvedString";

        // Resolver keeps its references in a private Map<String,Object> called "references"
        // Use reflection to inject our test reference.
        Field refsField = Resolver.class.getDeclaredField("references");
        refsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> refs = (Map<String, Object>) refsField.get(resolver);
        refs.put("myId", expected);

        // JsonObject that contains a $ref entry pointing to the id we just stored
        JsonObject jsonRef = new JsonObject();
        jsonRef.put("$ref", "myId");

        // ----- act -------------------------------------------------------------
        boolean resolved = resolver.valueToTarget(jsonRef);

        // ----- assert ----------------------------------------------------------
        assertTrue("valueToTarget should return true when $ref is present", resolved);

        // Resolver stores the resolved object in a private field called "target"
        Field targetField = Resolver.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Object actualTarget = targetField.get(resolver);
        assertEquals("Resolver target should be set to the referenced object", expected, actualTarget);

        // ----- additional check: no $ref -------------------------------------------------
        // JsonObject without a $ref should leave the resolver unchanged
        JsonObject jsonNoRef = new JsonObject();
        jsonNoRef.put("some", "value");

        // reset target to null for a clean check
        targetField.set(resolver, null);
        boolean notResolved = resolver.valueToTarget(jsonNoRef);
        assertFalse("valueToTarget should return false when no $ref field", notResolved);
        assertNull("Resolver target should remain null when no $ref", targetField.get(resolver));
    }
}
