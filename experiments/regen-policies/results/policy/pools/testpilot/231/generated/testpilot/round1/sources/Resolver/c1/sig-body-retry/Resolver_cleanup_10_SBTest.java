package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.*;

public class Resolver_cleanup_10_SBTest {

    /**
     * Subclass that exposes the protected cleanup() method as public for testing
     * and provides dummy implementations for the abstract methods of {@link Resolver}.
     */
    private static class TestResolver extends Resolver {
        @Override
        public Object resolveArray(Type type, List<Object> list) {
            return null;
        }

        @Override
        public Object resolveCollection(Type type, Collection<Object> collection) {
            return null;
        }

        @Override
        public Object resolveMap(Type type, Map<Object, Object> map) {
            return null;
        }

        @Override
        public Object resolveObject(Type type, Map<String, Object> map) {
            return null;
        }

        @Override
        public Object resolveValue(Type type, Object value) {
            return null;
        }

        /** expose the protected cleanup method */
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
        // All internal fields should now be null (the cleanup method null‑ifies them)
        assertNull(getField(resolver, "references"));
        assertNull(getField(resolver, "unresolvedRefs"));
        assertNull(getField(resolver, "mapsToRehash"));
        assertNull(getField(resolver, "missingFields"));
        assertNull(getField(resolver, "stack"));
        assertNull(getField(resolver, "visited"));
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
