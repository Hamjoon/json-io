package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;

public class Resolver_cleanup_10_SBTest {

    /**
     * Subclass that exposes the protected cleanup() method as public and provides dummy
     * implementations for the abstract methods of {@link Resolver}.
     */
    private static class TestResolver extends Resolver {
        public void invokeCleanup() {
            super.cleanup();
        }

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
        public Object resolvePrimitive(Type type, Object value) {
            return null;
        }

        @Override
        public Object resolveEnum(Type type, String name) {
            return null;
        }

        @Override
        public Object resolveClass(Type type) {
            return null;
        }

        @Override
        public Object resolveReference(Object ref) {
            return null;
        }

        @Override
        public Object resolveValue(Object value) {
            return null;
        }
    }

    /**
     * Helper to set a (possibly protected) field via reflection.
     */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = Resolver.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Helper to get a (possibly protected) field via reflection.
     */
    private static Object getField(Object target, String name) throws Exception {
        Field f = Resolver.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    public void testCleanup() throws Exception {
        // Arrange – create a resolver and populate its internal state
        TestResolver resolver = new TestResolver();

        // Populate collections with dummy data
        Map<Integer, Object> references = new HashMap<>();
        references.put(1, "one");
        List<Object> unresolvedRefs = new ArrayList<>();
        unresolvedRefs.add(new Object());
        List<Map<?, ?>> mapsToRehash = new ArrayList<>();
        mapsToRehash.add(new HashMap<>());
        Map<Object, Object> missingFields = new HashMap<>();
        missingFields.put("key", "value");
        List<Object> stack = new ArrayList<>();
        stack.add("stackItem");
        Set<Object> visited = new HashSet<>();
        visited.add("visitedItem");

        // Set the fields via reflection
        setField(resolver, "references", references);
        setField(resolver, "unresolvedRefs", unresolvedRefs);
        setField(resolver, "mapsToRehash", mapsToRehash);
        setField(resolver, "missingFields", missingFields);
        setField(resolver, "stack", stack);
        setField(resolver, "visited", visited);

        // Pre‑condition checks – ensure the fields are indeed populated
        assertNotNull(getField(resolver, "references"));
        assertFalse(((Map<?, ?>) getField(resolver, "references")).isEmpty());
        assertFalse(((Collection<?>) getField(resolver, "unresolvedRefs")).isEmpty());
        assertFalse(((Collection<?>) getField(resolver, "mapsToRehash")).isEmpty());
        assertFalse(((Map<?, ?>) getField(resolver, "missingFields")).isEmpty());
        assertFalse(((Collection<?>) getField(resolver, "stack")).isEmpty());
        assertFalse(((Collection<?>) getField(resolver, "visited")).isEmpty());

        // Act – invoke the cleanup logic
        resolver.invokeCleanup();

        // Assert – verify that collections are cleared, references are nulled
        assertNull("references should be null after cleanup", getField(resolver, "references"));
        assertNull("readOptions should be null after cleanup", getField(resolver, "readOptions"));
        assertNull("sealedSupplier should be null after cleanup", getField(resolver, "sealedSupplier"));

        assertTrue("unresolvedRefs should be empty after cleanup",
                ((Collection<?>) getField(resolver, "unresolvedRefs")).isEmpty());
        assertTrue("mapsToRehash should be empty after cleanup",
                ((Collection<?>) getField(resolver, "mapsToRehash")).isEmpty());
        assertTrue("missingFields should be empty after cleanup",
                ((Map<?, ?>) getField(resolver, "missingFields")).isEmpty());
        assertTrue("stack should be empty after cleanup",
                ((Collection<?>) getField(resolver, "stack")).isEmpty());
        assertTrue("visited should be empty after cleanup",
                ((Collection<?>) getField(resolver, "visited")).isEmpty());
    }
}
