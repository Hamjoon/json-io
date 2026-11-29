package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_traverseFields_1_SBTest {

    // Simple POJO used as the target of the JsonObject
    static class Dummy {
        // no fields needed for this test
    }

    // Subclass of ObjectResolver that returns a controllable ReadOptions instance
    static class TestObjectResolver extends ObjectResolver {
        private final ReadOptions readOptions;

        TestObjectResolver(ReadOptions readOptions,
                           ReferenceTracker referenceTracker,
                           Converter converter) {
            super(readOptions, referenceTracker, converter);
            this.readOptions = readOptions;
        }

        @Override
        public ReadOptions getReadOptions() {
            return readOptions;
        }

        // expose assignField as public so it can be verified with Mockito
        @Override
        public void assignField(JsonObject jsonObj, Injector injector, Object value) {
            super.assignField(jsonObj, injector, value);
        }
    }

    @Test
    public void testTraverseFields() {
        // ---------- Scenario 1: normal processing with an injector ----------
        // Mock JsonObject
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        Dummy dummyTarget = new Dummy();
        when(jsonObj.getTarget()).thenReturn(dummyTarget);
        // Prepare a single entry: key "field", value "value"
        Map.Entry<Object, Object> entry = new AbstractMap.SimpleEntry<>("field", "value");
        Set<Map.Entry<Object, Object>> entrySet = Collections.singleton(entry);
        when(jsonObj.entrySet()).thenReturn(entrySet);

        // Mock ReadOptions and Injector
        ReadOptions readOptions = mock(ReadOptions.class);
        Injector injector = mock(Injector.class);
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("field", injector);
        when(readOptions.getDeepInjectorMap(Dummy.class)).thenReturn(injectorMap);
        when(readOptions.getMissingFieldHandler()).thenReturn(null);

        // Mock the other collaborators required by ObjectResolver
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);

        // Spy on the resolver to verify assignField is invoked
        TestObjectResolver resolver = spy(new TestObjectResolver(readOptions, referenceTracker, converter));

        // Execute the method under test
        resolver.traverseFields(jsonObj);

        // Verify that JsonObject was marked finished
        verify(jsonObj, times(1)).setFinished();

        // Verify that assignField was called with the correct arguments
        verify(resolver, times(1)).assignField(eq(jsonObj), eq(injector), eq("value"));

        // ---------- Scenario 2: jsonObj already finished (early exit) ----------
        JsonObject finishedObj = mock(JsonObject.class);
        when(finishedObj.isFinished()).thenReturn(true);

        // Reset interactions on resolver spy
        clearInvocations(resolver);
        // Call traverseFields again with a finished JsonObject
        resolver.traverseFields(finishedObj);

        // Verify that setFinished and assignField were NOT called for the finished object
        verify(finishedObj, never()).setFinished();
        verify(resolver, never()).assignField(any(), any(), any());
    }
}
