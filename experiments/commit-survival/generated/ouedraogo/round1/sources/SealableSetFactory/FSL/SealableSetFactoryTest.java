package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.SealableSet;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class SealableSetFactoryTest {

    /**
     * Helper method that creates a {@link Resolver} via {@link JsonReader}.
     * The {@link JsonReader} constructor that takes an {@link java.io.InputStream}
     * and {@link ReadOptions} will initialise its internal resolver implementation.
     */
    private Resolver getResolver() {
        // an empty JSON document is sufficient – the resolver does not need any data
        JsonReader reader = new JsonReader(new ByteArrayInputStream(new byte[0]), new ReadOptions());
        return reader.getResolver();
    }

    @Test
    public void testNewInstanceReturnsSealableSetRegardlessOfClass() {
        Resolver resolver = getResolver();
        SealableSetFactory factory = new SealableSetFactory();

        // The factory ignores the supplied class, so we test with a few different values
        Object result1 = factory.newInstance(SealableSet.class, null, resolver);
        Object result2 = factory.newInstance(Set.class, new JsonObject(), resolver);
        Object result3 = factory.newInstance(HashSet.class, null, resolver);

        assertNotNull("Factory should never return null", result1);
        assertNotNull("Factory should never return null", result2);
        assertNotNull("Factory should never return null", result3);

        assertTrue("Result must be a SealableSet", result1 instanceof SealableSet);
        assertTrue("Result must be a SealableSet", result2 instanceof SealableSet);
        assertTrue("Result must be a SealableSet", result3 instanceof SealableSet);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testSealableSetBehaviour() {
        Resolver resolver = getResolver();
        SealableSetFactory factory = new SealableSetFactory();

        // Create a SealableSet via the factory
        Object obj = factory.newInstance(SealableSet.class, null, resolver);
        assertTrue("Factory must produce a SealableSet", obj instanceof SealableSet);
        SealableSet<String> set = (SealableSet<String>) obj;

        // Verify normal Set semantics before sealing
        assertTrue("New set must be empty", set.isEmpty());
        assertEquals("Size of a newly created set must be 0", 0, set.size());

        // Add a few elements
        assertTrue("add should return true for a new element", set.add("alpha"));
        assertTrue("add should return true for a second new element", set.add("beta"));
        assertFalse("add should return false for a duplicate element", set.add("alpha"));

        // Verify contents
        assertEquals("Set size after additions", 2, set.size());
        assertTrue("Set must contain 'alpha'", set.contains("alpha"));
        assertTrue("Set must contain 'beta'", set.contains("beta"));

        // Verify mutability after the resolver's sealed supplier is invoked (if it does anything)
        // The SealedSupplier may be a no‑op for the default resolver; we simply ensure that
        // calling it does not break normal Set operations.
        resolver.getSealedSupplier().get(); // invoke supplier – no exception expected

        // The set should still be usable (the default resolver does not actually seal the set)
        assertTrue("Set must still allow addition after supplier invocation", set.add("gamma"));
        assertTrue("Set must now contain 'gamma'", set.contains("gamma"));
        assertEquals("Set size after adding 'gamma'", 3, set.size());
    }

    @Test
    public void testDefaultIsObjectFinalReturnsFalse() {
        SealableSetFactory factory = new SealableSetFactory();
        // The default implementation in JsonReader.ClassFactory returns false.
        assertFalse("Default isObjectFinal should be false", factory.isObjectFinal());
    }

    @Test
    public void testGatherRemainingValuesDoesNotModifyArguments() {
        Resolver resolver = getResolver();
        SealableSetFactory factory = new SealableSetFactory();
        JsonObject jsonObject = new JsonObject();

        List<Object> arguments = new ArrayList<>();
        arguments.add("existing");
        Set<String> excluded = new HashSet<>();
        excluded.add("ignoreMe");

        // The default implementation should be a no‑op; ensure it does not throw and does not change the list.
        factory.gatherRemainingValues(resolver, jsonObject, arguments, excluded);
        assertEquals("Arguments list size must remain unchanged", 1, arguments.size());
        assertEquals("Argument content must remain unchanged", "existing", arguments.get(0));
    }
}
