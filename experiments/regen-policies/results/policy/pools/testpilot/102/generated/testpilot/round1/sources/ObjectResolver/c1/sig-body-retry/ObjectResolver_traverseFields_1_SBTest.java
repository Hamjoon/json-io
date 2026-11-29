package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_traverseFields_1_SBTest {

    // Simple POJO used as the target of the JsonObject
    public static class DummyTarget {
        public String field1;
        public String field2;
    }

    // Subclass ObjectResolver to expose/override the protected/public hooks
    private static class TestResolver extends ObjectResolver {
        private final ReadOptions readOptions;
        private Injector assignedInjector;
        private Object assignedRhs;
        private JsonObject assignedJsonObjForAssign;
        private JsonObject handledJsonObj;
        private Object handledRhs;
        private String handledKey;

        TestResolver(ReadOptions readOptions,
                     ReferenceTracker referenceTracker,
                     Converter converter) {
            super(readOptions, referenceTracker, converter);
            this.readOptions = readOptions;
        }

        @Override
        public ReadOptions getReadOptions() {
            return readOptions;
        }

        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            // capture the parameters for verification
            this.assignedJsonObjForAssign = jsonObj;
            this.assignedInjector = injector;
            this.assignedRhs = rhs;
        }

        @Override
        public void handleMissingField(JsonObject jsonObj, Object rhs, String key) {
            // capture the parameters for verification
            this.handledJsonObj = jsonObj;
            this.handledRhs = rhs;
            this.handledKey = key;
        }

        // getters for verification
        Injector getAssignedInjector() { return assignedInjector; }
        Object getAssignedRhs() { return assignedRhs; }
        JsonObject getAssignedJsonObj() { return assignedJsonObjForAssign; }
        JsonObject getHandledJsonObj() { return handledJsonObj; }
        Object getHandledRhs() { return handledRhs; }
        String getHandledKey() { return handledKey; }
    }

    @Test
    public void testTraverseFields() {
        // ----- Arrange -----
        // Mock JsonObject
        JsonObject jsonObj = mock(JsonObject.class);
        DummyTarget target = new DummyTarget();
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(target);

        // Prepare entries: one with injector, one without
        Map.Entry<Object, Object> entryWithInjector = new AbstractMap.SimpleEntry<>("field1", "value1");
        Map.Entry<Object, Object> entryWithoutInjector = new AbstractMap.SimpleEntry<>("field2", "value2");
        Set<Map.Entry<Object, Object>> entrySet = new HashSet<>();
        entrySet.add(entryWithInjector);
        entrySet.add(entryWithoutInjector);
        when(jsonObj.entrySet()).thenReturn(entrySet);

        // Mock Injector
        Injector mockInjector = mock(Injector.class);

        // Mock ReadOptions
        ReadOptions readOptions = mock(ReadOptions.class);
        // Injector map contains only "field1"
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("field1", mockInjector);
        when(readOptions.getDeepInjectorMap(DummyTarget.class)).thenReturn(injectorMap);
        // Provide a non‑null missing field handler (type is MissingFieldHandler)
        MissingFieldHandler dummyMissingHandler = mock(MissingFieldHandler.class);
        when(readOptions.getMissingFieldHandler()).thenReturn(dummyMissingHandler);

        // Mock the other constructor dependencies
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);

        // Create resolver that uses the mocked ReadOptions
        TestResolver resolver = new TestResolver(readOptions, referenceTracker, converter);

        // ----- Act -----
        resolver.traverseFields(jsonObj);

        // ----- Assert -----
        // Verify jsonObj was marked finished
        verify(jsonObj).setFinished();

        // Verify assignField was called for the entry with an injector
        assertSame(jsonObj, resolver.getAssignedJsonObj());
        assertSame(mockInjector, resolver.getAssignedInjector());
        assertEquals("value1", resolver.getAssignedRhs());

        // Verify handleMissingField was called for the entry without an injector
        assertSame(jsonObj, resolver.getHandledJsonObj());
        assertEquals("value2", resolver.getHandledRhs());
        assertEquals("field2", resolver.getHandledKey());
    }
}
