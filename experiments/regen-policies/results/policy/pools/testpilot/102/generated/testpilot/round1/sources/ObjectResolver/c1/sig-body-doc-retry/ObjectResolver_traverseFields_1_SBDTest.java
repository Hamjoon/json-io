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
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;

/**
 * Tests for {@link ObjectResolver#traverseFields(JsonObject)}.
 */
public class ObjectResolver_traverseFields_1_SBDTest {

    @Test
    public void testTraverseFields() {
        // ----- Arrange -------------------------------------------------------
        // Mock the JsonObject that will be passed to traverseFields
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Object target = new Object();

        // First call: jsonObj is not finished
        Mockito.when(jsonObj.isFinished()).thenReturn(false);
        Mockito.when(jsonObj.getTarget()).thenReturn(target);

        // Create two entries: one with an injector, one without
        Map.Entry<Object, Object> entryWithInjector = new AbstractMap.SimpleEntry<>("field1", "value1");
        Map.Entry<Object, Object> entryWithoutInjector = new AbstractMap.SimpleEntry<>("field2", "value2");
        Set<Map.Entry<Object, Object>> entrySet = new HashSet<>();
        entrySet.add(entryWithInjector);
        entrySet.add(entryWithoutInjector);
        Mockito.when(jsonObj.entrySet()).thenReturn(entrySet);

        // Mock an Injector for "field1"
        Injector injector = Mockito.mock(Injector.class);

        // Mock ReadOptions to supply the injector map and a missing‑field handler
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        Map<String, Injector> injectorMap = new java.util.HashMap<>();
        injectorMap.put("field1", injector);
        Mockito.when(readOptions.getDeepInjectorMap(target.getClass())).thenReturn(injectorMap);

        // Return a non‑null MissingFieldHandler so that handleMissingField is exercised
        MissingFieldHandler missingHandler = Mockito.mock(MissingFieldHandler.class);
        Mockito.when(readOptions.getMissingFieldHandler()).thenReturn(missingHandler);

        // Mock the other constructor dependencies
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        // Spy on ObjectResolver so we can verify protected method calls
        ObjectResolver resolver = Mockito.spy(new ObjectResolver(readOptions, referenceTracker, converter));
        // Ensure the spy returns our readOptions when getReadOptions() is called (if the method is overridden)
        Mockito.doReturn(readOptions).when(resolver).getReadOptions();

        // ----- Act -----------------------------------------------------------
        resolver.traverseFields(jsonObj);

        // ----- Assert --------------------------------------------------------
        // Verify that assignField was called for the entry that had an injector
        Mockito.verify(resolver, times(1)).assignField(eq(jsonObj), eq(injector), eq("value1"));
        // Verify that handleMissingField was called for the entry without an injector
        Mockito.verify(resolver, times(1)).handleMissingField(eq(jsonObj), eq("value2"), eq("field2"));

        // ----- Re‑Act --------------------------------------------------------
        // Simulate that the JsonObject is now marked as finished
        Mockito.when(jsonObj.isFinished()).thenReturn(true);
        resolver.traverseFields(jsonObj);

        // ----- Re‑Assert -----------------------------------------------------
        // No additional calls should have been made after the early‑exit
        Mockito.verify(resolver, times(1)).assignField(Mockito.any(), Mockito.any(), Mockito.any());
        Mockito.verify(resolver, times(1)).handleMissingField(Mockito.any(), Mockito.any(), Mockito.any());
    }
}
