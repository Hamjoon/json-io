package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class Resolver_cleanup_10_SBTest {

    /**
     * Subclass that makes the protected cleanup() method visible for the test.
     */
    static class TestResolver extends Resolver {
        void callCleanup() {
            super.cleanup();
        }
    }

    @Test
    public void testCleanup() throws Exception {
        // Create a spy so we can verify that the protected helper methods are invoked.
        TestResolver resolver = Mockito.spy(new TestResolver());

        // --------------------------------------------------------------------
        // Populate the internal state with non‑empty values so we can verify they
        // are cleared / nulled by cleanup().
        // --------------------------------------------------------------------
        setField(resolver, "references", new HashMap<>());
        setField(resolver, "unresolvedRefs", new ArrayList<>());
        setField(resolver, "mapsToRehash", new HashSet<>());
        setField(resolver, "missingFields", new HashMap<>());
        setField(resolver, "stack", new ArrayDeque<>());
        setField(resolver, "visited", new HashSet<>());
        setField(resolver, "readOptions", new JsonReader.Options());

        // The sealedSupplier field type is not part of the public API, obtain it
        // via reflection and create a Mockito mock for it. The mock must implement
        // a void seal() method – the real type does, so the mock will work.
        Field sealedField = Resolver.class.getDeclaredField("sealedSupplier");
        sealedField.setAccessible(true);
        Object sealedMock = Mockito.mock(sealedField.getType());
        sealedField.set(resolver, sealedMock);

        // --------------------------------------------------------------------
        // Invoke the method under test.
        // --------------------------------------------------------------------
        resolver.callCleanup();

        // --------------------------------------------------------------------
        // Verify that the helper methods were called exactly once.
        // They are protected, but the test class is in the same package, so
        // Mockito can see them.
        // --------------------------------------------------------------------
        Mockito.verify(resolver, Mockito.times(1)).patchUnresolvedReferences();
        Mockito.verify(resolver, Mockito.times(1)).rehashMaps();
        Mockito.verify(resolver, Mockito.times(1)).handleMissingFields();

        // --------------------------------------------------------------------
        // Verify that sealedSupplier.seal() was invoked.
        // --------------------------------------------------------------------
        Mockito.verify(sealedMock, Mockito.times(1)).seal();

        // --------------------------------------------------------------------
        // Verify that the fields have been cleared / nulled.
        // --------------------------------------------------------------------
        assertNull("references should be null after cleanup", getField(resolver, "references"));
        assertNull("unresolvedRefs should be null after cleanup", getField(resolver, "unresolvedRefs"));
        assertNull("mapsToRehash should be null after cleanup", getField(resolver, "mapsToRehash"));
        assertNull("missingFields should be null after cleanup", getField(resolver, "missingFields"));
        assertNull("stack should be null after cleanup", getField(resolver, "stack"));
        assertNull("visited should be null after cleanup", getField(resolver, "visited"));
        assertNull("readOptions should be null after cleanup", getField(resolver, "readOptions"));
        assertNull("sealedSupplier should be null after cleanup", getField(resolver, "sealedSupplier"));
    }

    /**
     * Helper to set a private / protected field via reflection.
     */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = Resolver.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Helper to read a private / protected field via reflection.
     */
    private static Object getField(Object target, String name) throws Exception {
        Field f = Resolver.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
}
