package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.*;
import org.mockito.Mockito;

/**
 * Tests the protected cleanup() method of {@link Resolver}.
 */
public class Resolver_cleanup_10_SBTest {

    /** Simple interface used to mock the sealed supplier inside Resolver. */
    public interface SealedSupplier {
        void seal();
    }

    /**
     * Subclass of Resolver that makes the protected cleanup() method public and
     * overrides the three internal hook methods so we can verify they were called.
     * All abstract methods of {@link Resolver} are given trivial implementations
     * because they are not relevant for this test.
     */
    public static class TestResolver extends Resolver {
        boolean patchCalled = false;
        boolean rehashCalled = false;
        boolean missingCalled = false;

        @Override
        protected void patchUnresolvedReferences() {
            patchCalled = true;
        }

        @Override
        protected void rehashMaps() {
            rehashCalled = true;
        }

        @Override
        protected void handleMissingFields() {
            missingCalled = true;
        }

        /** Expose the protected cleanup() for testing. */
        public void invokeCleanup() {
            super.cleanup();
        }

        /* -----------------------------------------------------------------
         * Trivial implementations of the abstract methods required by Resolver.
         * They are never exercised by this test.
         * ----------------------------------------------------------------- */
        @Override
        protected Object resolveArray(Type type, List<Object> list) {
            return null;
        }

        @Override
        protected Object resolveCollection(Type type, Collection<Object> collection) {
            return null;
        }

        @Override
        protected Object resolveMap(Type type, Map<Object, Object> map) {
            return null;
        }

        @Override
        protected Object resolveObject(Type type, Object obj) {
            return null;
        }
    }

    @Test
    public void testCleanup() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a resolver with non‑empty internal state
        // --------------------------------------------------------------------
        TestResolver resolver = new TestResolver();

        // Populate collections with dummy data
        setField(resolver, "references", new HashMap<Long, Object>() {{ put(1L, "one"); }});
        setField(resolver, "unresolvedRefs", new ArrayList<Object>() {{ add("unresolved"); }});
        setField(resolver, "mapsToRehash", new ArrayList<Map<?,?>>() {{ add(new HashMap<>()); }});
        setField(resolver, "missingFields", new ArrayList<Object>() {{ add("missing"); }});
        setField(resolver, "stack", new ArrayDeque<Object>() {{ push("stackItem"); }});
        setField(resolver, "visited", new HashSet<Object>() {{ add("visited"); }});
        // readOptions is a package‑private field; we can leave it null – the
        // test only checks that it is null after cleanup.

        // Mock the sealed supplier and inject it
        SealedSupplier sealedMock = Mockito.mock(SealedSupplier.class);
        setField(resolver, "sealedSupplier", sealedMock);

        // --------------------------------------------------------------------
        // Act – invoke the cleanup logic
        // --------------------------------------------------------------------
        resolver.invokeCleanup();

        // --------------------------------------------------------------------
        // Assert – verify that the three hook methods were called
        // --------------------------------------------------------------------
        assertTrue("patchUnresolvedReferences should have been called", resolver.patchCalled);
        assertTrue("rehashMaps should have been called", resolver.rehashCalled);
        assertTrue("handleMissingFields should have been called", resolver.missingCalled);

        // --------------------------------------------------------------------
        // Assert – verify that collections were cleared and then nulled
        // --------------------------------------------------------------------
        assertNull("references should be null after cleanup", getField(resolver, "references"));
        assertNull("unresolvedRefs should be null after cleanup", getField(resolver, "unresolvedRefs"));
        assertNull("mapsToRehash should be null after cleanup", getField(resolver, "mapsToRehash"));
        assertNull("missingFields should be null after cleanup", getField(resolver, "missingFields"));
        assertNull("stack should be null after cleanup", getField(resolver, "stack"));
        assertNull("visited should be null after cleanup", getField(resolver, "visited"));
        assertNull("readOptions should be null after cleanup", getField(resolver, "readOptions"));
        assertNull("sealedSupplier should be null after cleanup", getField(resolver, "sealedSupplier"));

        // --------------------------------------------------------------------
        // Verify that the sealed supplier's seal() method was invoked exactly once
        // --------------------------------------------------------------------
        Mockito.verify(sealedMock, Mockito.times(1)).seal();
    }

    /** Helper to set a (possibly private) field via reflection. */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** Helper to read a (possibly private) field via reflection. */
    private static Object getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return f.get(target);
    }

    /** Walk the class hierarchy to locate the declared field. */
    private static Field findField(Class<?> cls, String name) throws NoSuchFieldException {
        Class<?> cur = cls;
        while (cur != null) {
            try {
                return cur.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                cur = cur.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + cls);
    }
}
