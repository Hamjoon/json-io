package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.*;

public class Resolver_cleanup_10_SBTest {

    /**
     * Subclass that exposes the protected cleanup() method as public for testing.
     */
    private static class TestResolver extends Resolver {
        public void doCleanup() {
            super.cleanup();
        }
    }

    @Test
    public void testCleanup() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a resolver and populate its internal state
        // ------------------------------------------------------------
        TestResolver resolver = new TestResolver();

        // references – Map
        Map<String, Object> refs = new HashMap<>();
        refs.put("key", "value");
        setField(resolver, "references", refs);

        // unresolvedRefs – List
        List<Object> unresolved = new ArrayList<>();
        unresolved.add("unresolved");
        setField(resolver, "unresolvedRefs", unresolved);

        // mapsToRehash – Set
        Set<Object> rehash = new HashSet<>();
        rehash.add("map");
        setField(resolver, "mapsToRehash", rehash);

        // missingFields – Set
        Set<String> missing = new HashSet<>();
        missing.add("missing");
        setField(resolver, "missingFields", missing);

        // stack – Deque
        Deque<Object> stack = new ArrayDeque<>();
        stack.push("stackItem");
        setField(resolver, "stack", stack);

        // visited – Set
        Set<Object> visited = new HashSet<>();
        visited.add("visited");
        setField(resolver, "visited", visited);

        // readOptions – JsonReader.Options (use a real instance)
        JsonReader.Options options = new JsonReader.Options();
        setField(resolver, "readOptions", options);

        // sealedSupplier – any object (we only need to verify it is cleared)
        Object sealedSupplier = new Object();
        setField(resolver, "sealedSupplier", sealedSupplier);

        // ------------------------------------------------------------
        // Act – invoke the cleanup logic
        // ------------------------------------------------------------
        resolver.doCleanup();

        // ------------------------------------------------------------
        // Assert – internal fields have been cleared / nulled as expected
        // ------------------------------------------------------------
        // collections cleared (size == 0)
        assertTrue(((Map<?, ?>) getField(resolver, "references")).isEmpty());
        assertTrue(((List<?>) getField(resolver, "unresolvedRefs")).isEmpty());
        assertTrue(((Set<?>) getField(resolver, "mapsToRehash")).isEmpty());
        assertTrue(((Set<?>) getField(resolver, "missingFields")).isEmpty());
        assertTrue(((Deque<?>) getField(resolver, "stack")).isEmpty());
        assertTrue(((Set<?>) getField(resolver, "visited")).isEmpty());

        // fields set to null
        assertNull(getField(resolver, "references"));
        assertNull(getField(resolver, "readOptions"));
        assertNull(getField(resolver, "sealedSupplier"));
    }

    /**
     * Helper to set a private/protected field via reflection.
     */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = Resolver.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Helper to get a private/protected field via reflection.
     */
    private static Object getField(Object target, String name) throws Exception {
        Field f = Resolver.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
}
