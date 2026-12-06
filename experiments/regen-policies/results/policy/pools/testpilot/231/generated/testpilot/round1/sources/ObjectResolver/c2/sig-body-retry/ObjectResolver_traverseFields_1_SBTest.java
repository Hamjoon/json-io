package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_traverseFields_1_SBTest {

    /** Simple POJO used as the target of the JsonObject */
    public static class Dummy {
        public String value;
    }

    @Test
    public void testTraverseFields() {
        // ----- Arrange -------------------------------------------------------
        // Mock JsonObject
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        Dummy target = new Dummy();
        when(jsonObj.getTarget()).thenReturn(target);
        // Prepare entries: one with an injector, one without
        Map.Entry<Object, Object> entryWithInjector = new AbstractMap.SimpleEntry<>("present", "rhsValue");
        Map.Entry<Object, Object> entryWithoutInjector = new AbstractMap.SimpleEntry<>("absent", "ignoredValue");
        Set<Map.Entry<Object, Object>> entrySet = new HashSet<>();
        entrySet.add(entryWithInjector);
        entrySet.add(entryWithoutInjector);
        when(jsonObj.entrySet()).thenReturn(entrySet);
        // Mock Injector that would be returned for key "present"
        Injector injector = mock(Injector.class);
        // Mock ReadOptions to supply the injector map
        ReadOptions readOptions = mock(ReadOptions.class);
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("present", injector);
        when(readOptions.getDeepInjectorMap(Dummy.class)).thenReturn(injectorMap);
        // No missing‑field handler (null) – we only care about the injector path
        when(readOptions.getMissingFieldHandler()).thenReturn(null);
        // Mock the other constructor dependencies
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);
        // Spy on ObjectResolver so we can verify internal calls
        ObjectResolver resolver = spy(new ObjectResolver(readOptions, referenceTracker, converter));

        // ----- Act -----------------------------------------------------------
        resolver.traverseFields(jsonObj);

        // ----- Assert --------------------------------------------------------
        // JsonObject should be marked finished
        verify(jsonObj, times(1)).setFinished();

        // assignField should be invoked exactly once for the key that has an injector
        verify(resolver, times(1)).assignField(jsonObj, injector, "rhsValue");

        // No call to assignField for the key without an injector
        verify(resolver, never()).assignField(eq(jsonObj), eq(null), any());

        // Since there is no missing‑field handler, handleMissingField must not be called
        verify(resolver, never()).handleMissingField(any(JsonObject.class), any(), anyString());
    }
}
