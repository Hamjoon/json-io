package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ObjectResolver#traverseFields(JsonObject)}.
 */
public class ObjectResolver_traverseFields_1_SBDTest {

    /** Simple POJO used as the target object for the JsonObject. */
    private static class Dummy {
        // no fields needed for this test
    }

    /**
     * Subclass of {@link ObjectResolver} that overrides the public hook methods
     * so the test can verify that they are invoked correctly.
     */
    private static class TestObjectResolver extends ObjectResolver {
        // flags for verification
        boolean assignCalled = false;
        Injector assignInjector = null;
        Object assignRhs = null;

        boolean handleCalled = false;
        Object handleRhs = null;
        String handleKey = null;

        // injected ReadOptions (kept for getReadOptions())
        private final ReadOptions readOptions;

        TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter conv) {
            super(ro, rt, conv);
            this.readOptions = ro;
        }

        @Override
        public ReadOptions getReadOptions() {
            return readOptions;
        }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            assignCalled = true;
            assignInjector = injector;
            assignRhs = rhs;
        }

        @Override
        public void handleMissingField(JsonObject jsonObj, Object rhs, String key) {
            handleCalled = true;
            handleRhs = rhs;
            handleKey = key;
        }
    }

    @Test
    public void testTraverseFields() {
        // ----- Arrange -------------------------------------------------------
        Dummy target = new Dummy();

        // Mock JsonObject
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.isFinished()).thenReturn(false);
        Mockito.doNothing().when(jsonObj).setFinished();
        Mockito.when(jsonObj.getTarget()).thenReturn(target);

        // Prepare entries: one with an injector, one without
        Set<Map.Entry<Object, Object>> entries = new HashSet<>();
        entries.add(new AbstractMap.SimpleEntry<>("field1", "value1"));
        entries.add(new AbstractMap.SimpleEntry<>("field2", "value2"));
        Mockito.when(jsonObj.entrySet()).thenReturn(entries);

        // Mock Injector for "field1"
        Injector injector = Mockito.mock(Injector.class);

        // Mock ReadOptions and its collaborators
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("field1", injector);
        Mockito.when(readOptions.getDeepInjectorMap(Dummy.class)).thenReturn(injectorMap);

        // Provide a non‑null missing‑field handler to trigger handleMissingField()
        MissingFieldHandler missingHandler = Mockito.mock(MissingFieldHandler.class);
        Mockito.when(readOptions.getMissingFieldHandler()).thenReturn(missingHandler);

        // Mock the other constructor arguments required by ObjectResolver
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        // Use the test subclass of ObjectResolver
        TestObjectResolver resolver = new TestObjectResolver(readOptions, referenceTracker, converter);

        // ----- Act -----------------------------------------------------------
        resolver.traverseFields(jsonObj);

        // ----- Assert --------------------------------------------------------
        // Verify that the JsonObject was marked as finished
        Mockito.verify(jsonObj, Mockito.times(1)).setFinished();

        // Verify that assignField was called for the entry with an injector
        assertTrue("assignField should have been called", resolver.assignCalled);
        assertSame("Injector passed to assignField should be the mocked one", injector, resolver.assignInjector);
        assertEquals("RHS value passed to assignField should match", "value1", resolver.assignRhs);

        // Verify that handleMissingField was called for the entry without an injector
        assertTrue("handleMissingField should have been called", resolver.handleCalled);
        assertEquals("RHS value passed to handleMissingField should match", "value2", resolver.handleRhs);
        assertEquals("Key passed to handleMissingField should match", "field2", resolver.handleKey);
    }
}
