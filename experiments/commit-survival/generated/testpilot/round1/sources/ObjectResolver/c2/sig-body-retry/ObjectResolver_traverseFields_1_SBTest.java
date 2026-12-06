package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link ObjectResolver#traverseFields(JsonObject)}.
 */
public class ObjectResolver_traverseFields_1_SBTest {

    // Simple POJO used as the target of the JsonObject
    public static class Dummy {
        public String value;
    }

    @Test
    public void testTraverseFields() {
        // ----- Arrange -------------------------------------------------------
        // Create a dummy target instance
        Dummy target = new Dummy();

        // Prepare a JsonObject mock
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);

        // Build a map that will be returned by jsonObj.entrySet()
        Map<Object, Object> jsonMap = new HashMap<>();
        jsonMap.put("hasInjector", "value1");   // entry that has an injector
        jsonMap.put("noInjector", "value2");    // entry that does NOT have an injector
        @SuppressWarnings("unchecked")
        Set<Map.Entry<Object, Object>> entrySet = (Set<Map.Entry<Object, Object>>) (Set<?>) jsonMap.entrySet();
        when(jsonObj.entrySet()).thenReturn(entrySet);

        // Mock an Injector for the "hasInjector" key
        Injector injector = mock(Injector.class);

        // Mock ReadOptions to supply the injector map and a missing‑field handler
        ReadOptions readOptions = mock(ReadOptions.class);
        Map<String, Injector> injectorMap = Collections.singletonMap("hasInjector", injector);
        when(readOptions.getDeepInjectorMap(Dummy.class)).thenReturn(injectorMap);
        MissingFieldHandler missingHandler = mock(MissingFieldHandler.class);
        when(readOptions.getMissingFieldHandler()).thenReturn(missingHandler);

        // Mock the other collaborators required by ObjectResolver's constructor
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);

        // Spy the ObjectResolver so we can stub/verify protected methods
        ObjectResolver resolver = Mockito.spy(new ObjectResolver(readOptions, referenceTracker, converter));

        // Stub assignField and handleMissingField to do nothing (they are protected)
        doNothing().when(resolver).assignField(eq(jsonObj), eq(injector), eq("value1"));
        doNothing().when(resolver).handleMissingField(eq(jsonObj), eq("value2"), eq("noInjector"));

        // ----- Act -----------------------------------------------------------
        resolver.traverseFields(jsonObj);

        // ----- Assert --------------------------------------------------------
        // Verify that assignField was called for the entry with an injector
        verify(resolver, times(1)).assignField(eq(jsonObj), eq(injector), eq("value1"));

        // Verify that handleMissingField was called for the entry without an injector
        verify(resolver, times(1)).handleMissingField(eq(jsonObj), eq("value2"), eq("noInjector"));

        // Ensure no other interactions occurred
        verifyNoMoreInteractions(resolver, injector, missingHandler);
    }
}
