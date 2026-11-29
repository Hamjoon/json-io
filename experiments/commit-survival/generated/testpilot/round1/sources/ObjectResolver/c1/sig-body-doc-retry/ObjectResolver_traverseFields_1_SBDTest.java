package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.MissingFieldHandler;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_traverseFields_1_SBDTest {

    // a simple dummy target class – its actual fields are irrelevant for this test
    private static class Dummy {}

    @Test
    public void testTraverseFields() {
        // ----- arrange -------------------------------------------------------
        // mock the JsonObject that will be passed to traverseFields
        JsonObject jsonObj = mock(JsonObject.class);
        Dummy target = new Dummy();
        when(jsonObj.getTarget()).thenReturn(target);

        // create two entries: one that has an injector, one that does not
        Map.Entry<Object, Object> knownEntry   = new AbstractMap.SimpleEntry<>("known",   "value1");
        Map.Entry<Object, Object> unknownEntry = new AbstractMap.SimpleEntry<>("unknown", "value2");
        Set<Map.Entry<Object, Object>> entrySet = new HashSet<>();
        entrySet.add(knownEntry);
        entrySet.add(unknownEntry);
        when(jsonObj.entrySet()).thenReturn(entrySet);

        // mock the ReadOptions that ObjectResolver will obtain
        ReadOptions readOptions = mock(ReadOptions.class);
        Injector injector = mock(Injector.class);
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("known", injector);
        when(readOptions.getDeepInjectorMap(target.getClass())).thenReturn(injectorMap);
        // return a non‑null missing‑field handler so that handleMissingField is exercised
        MissingFieldHandler missingFieldHandler = mock(MissingFieldHandler.class);
        when(readOptions.getMissingFieldHandler()).thenReturn(missingFieldHandler);

        // mock the other collaborators required by ObjectResolver's constructor
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);

        // spy the ObjectResolver so we can stub/verify its protected helpers
        ObjectResolver resolver = spy(new ObjectResolver(readOptions, referenceTracker, converter));
        // make getReadOptions() return our mock (already supplied via constructor, but keep for safety)
        doReturn(readOptions).when(resolver).getReadOptions();

        // stub the helper methods – we only care that they are invoked with the right args
        doNothing().when(resolver).assignField(eq(jsonObj), eq(injector), eq("value1"));
        doNothing().when(resolver).handleMissingField(eq(jsonObj), eq("value2"), eq("unknown"));

        // ----- act -----------------------------------------------------------
        resolver.traverseFields(jsonObj);

        // ----- assert ---------------------------------------------------------
        // verify that assignField was called exactly once for the known key
        verify(resolver, times(1)).assignField(eq(jsonObj), eq(injector), eq("value1"));
        // verify that handleMissingField was called exactly once for the unknown key
        verify(resolver, times(1)).handleMissingField(eq(jsonObj), eq("value2"), eq("unknown"));
        // no other interactions with the resolver's helpers
        verifyNoMoreInteractions(resolver);
    }
}
