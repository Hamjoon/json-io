package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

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

    /** Simple POJO used as the target of the JsonObject. */
    public static class Dummy {
        public String hasInjector;
        public String noInjector;
    }

    @Test
    public void testTraverseFields() {
        // ----- Arrange ---------------------------------------------------------

        // 1. Target object that the JsonObject will wrap.
        Dummy target = new Dummy();

        // 2. Build a map that mimics the JsonObject's internal map.
        Map<String, Object> jsonMap = new HashMap<>();
        jsonMap.put("hasInjector", "value1");   // entry that has an Injector
        jsonMap.put("noInjector", "value2");    // entry that does NOT have an Injector

        // 3. Mock the JsonObject.
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        // entrySet() must return a Set<Map.Entry<Object,Object>> – we cast safely.
        @SuppressWarnings("unchecked")
        Set<Map.Entry<Object, Object>> entrySet = (Set) jsonMap.entrySet();
        when(jsonObj.entrySet()).thenReturn(entrySet);

        // 4. Mock an Injector for the "hasInjector" key.
        Injector injector = mock(Injector.class);

        // 5. Prepare the injector map that ReadOptions will return.
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("hasInjector", injector);   // only one key has an injector

        // 6. Mock ReadOptions.
        ReadOptions readOptions = mock(ReadOptions.class);
        when(readOptions.getDeepInjectorMap(Dummy.class)).thenReturn(injectorMap);
        // Return a non‑null MissingFieldHandler to force the else‑if branch.
        MissingFieldHandler missingFieldHandler = mock(MissingFieldHandler.class);
        when(readOptions.getMissingFieldHandler()).thenReturn(missingFieldHandler);

        // 7. Create the ObjectResolver (constructor requires three arguments) and spy it.
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);
        ObjectResolver resolver = Mockito.spy(new ObjectResolver(readOptions, referenceTracker, converter));

        // 8. Stub out the side‑effect methods – we only care that they are invoked.
        doNothing().when(resolver).assignField(any(JsonObject.class), any(Injector.class), any());
        doNothing().when(resolver).handleMissingField(any(JsonObject.class), any(), anyString());

        // ----- Act -------------------------------------------------------------

        resolver.traverseFields(jsonObj);

        // ----- Assert ----------------------------------------------------------

        // Verify that assignField was called exactly once with the correct injector and RHS.
        verify(resolver, times(1)).assignField(eq(jsonObj), eq(injector), eq("value1"));

        // Verify that handleMissingField was called exactly once for the key without an injector.
        verify(resolver, times(1)).handleMissingField(eq(jsonObj), eq("value2"), eq("noInjector"));

        // Ensure no extra interactions.
        verifyNoMoreInteractions(resolver);
    }
}
