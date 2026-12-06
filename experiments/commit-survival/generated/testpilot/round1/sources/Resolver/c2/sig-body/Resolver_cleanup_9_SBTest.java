package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.*;

public class Resolver_cleanup_9_SBTest {

    /**
     * Subclass that makes the protected {@code cleanup()} method visible for the test.
     */
    private static class TestResolver extends Resolver {
        // expose cleanup as public for the test
        public void invokeCleanup() {
            super.cleanup();
        }
    }

    @Test
    public void testCleanup() throws Exception {
        // ------------------------------------------------------------
        // 1. Create a resolver instance and populate its internal state
        // ------------------------------------------------------------
        TestResolver resolver = new TestResolver();

        // Helper to set a protected field via reflection
        java.util.function.BiConsumer<String, Object> setField = (name, value) -> {
            try {
                Field f = Resolver.class.getDeclaredField(name);
                f.setAccessible(true);
                f.set(resolver, value);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // Populate collections with dummy data
        Map<Object, Object> references = new HashMap<>();
        references.put("key", "value");
        setField.accept("references", references);

        Map<Object, Object> unresolvedRefs = new HashMap<>();
        unresolvedRefs.put("uKey", "uValue");
        setField.accept("unresolvedRefs", unresolvedRefs);

        Map<Object, Object> prettyMaps = new HashMap<>();
        prettyMaps.put("pKey", "pValue");
        setField.accept("prettyMaps", prettyMaps);

        Map<Object, Object> missingFields = new HashMap<>();
        missingFields.put("mKey", "mValue");
        setField.accept("missingFields", missingFields);

        Deque<Object> stack = new ArrayDeque<>();
        stack.push("stackItem");
        setField.accept("stack", stack);

        Set<Object> visited = new HashSet<>();
        visited.add("visitedItem");
        setField.accept("visited", visited);

        // readOptions – use a real instance if the class exists, otherwise null
        try {
            Class<?> optsClass = Class.forName("com.cedarsoftware.io.JsonReader$Options");
            Object opts = optsClass.getDeclaredConstructor().newInstance();
            setField.accept("readOptions", opts);
        } catch (ClassNotFoundException ignored) {
            setField.accept("readOptions", null);
        }

        // ------------------------------------------------------------
        // 2. Prepare a mock for the sealedSupplier so we can verify seal()
        // ------------------------------------------------------------
        // Obtain the field type via reflection (it may be a private inner class)
        Field sealedField = Resolver.class.getDeclaredField("sealedSupplier");
        sealedField.setAccessible(true);
        Class<?> sealedClass = sealedField.getType();

        Object sealedMock = Mockito.mock(sealedClass);
        setField.accept("sealedSupplier", sealedMock);

        // ------------------------------------------------------------
        // 3. Invoke the method under test
        // ------------------------------------------------------------
        resolver.invokeCleanup();

        // ------------------------------------------------------------
        // 4. Verify that internal helper methods were called
        // ------------------------------------------------------------
        // The protected helper methods are not public, but we can verify their
        // side‑effects (clearing of collections) and that sealedSupplier.seal()
        // was invoked.
        Mockito.verify(sealedMock, Mockito.times(1)).seal();

        // ------------------------------------------------------------
        // 5. Verify that all collections/maps have been cleared and fields nulled
        // ------------------------------------------------------------
        // Helper to read a protected field via reflection
        java.util.function.Function<String, Object> getField = (name) -> {
            try {
                Field f = Resolver.class.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(resolver);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // After cleanup the collections should be null (the code sets them to null)
        assertNull("references should be null after cleanup", getField.apply("references"));
        assertNull("unresolvedRefs should be null after cleanup", getField.apply("unresolvedRefs"));
        assertNull("prettyMaps should be null after cleanup", getField.apply("prettyMaps"));
        assertNull("missingFields should be null after cleanup", getField.apply("missingFields"));
        assertNull("stack should be null after cleanup", getField.apply("stack"));
        assertNull("visited should be null after cleanup", getField.apply("visited"));
        assertNull("readOptions should be null after cleanup", getField.apply("readOptions"));
        assertNull("sealedSupplier should be null after cleanup", getField.apply("sealedSupplier"));
    }
}
