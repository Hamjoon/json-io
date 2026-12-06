package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.AbstractMap;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MapResolver_traverseFields_2_SBDTest {

    @Test
    public void testTraverseFields() {
        // ----- Arrange -------------------------------------------------------
        // Mock the JsonObject that will be passed to traverseFields
        JsonObject jsonObj = mock(JsonObject.class);
        JsonObject refObj   = mock(JsonObject.class);   // the value that contains a @ref
        JsonObject targetObj = mock(JsonObject.class); // the object that the @ref should resolve to

        // jsonObj has no target (so injectorMap will be null)
        when(jsonObj.getTarget()).thenReturn(null);

        // Build a single entry: field name "a" -> refObj
        Set<Map.Entry<Object, Object>> entrySet = new HashSet<>();
        entrySet.add(new AbstractMap.SimpleEntry<>("a", refObj));
        when(jsonObj.entrySet()).thenReturn(entrySet);

        // refObj reports a reference id of 5L
        when(refObj.getReferenceId()).thenReturn(5L);

        // Mock the ReferenceTracker to return targetObj for id 5
        ReferenceTracker refTracker = mock(ReferenceTracker.class);
        when(refTracker.getOrThrow(5L)).thenReturn(targetObj);

        // Mock the other collaborators – they are not exercised in this test
        Converter converter = mock(Converter.class);
        ReadOptions readOptions = mock(ReadOptions.class);
        // injector map is null because jsonObj.getTarget() is null
        when(readOptions.getDeepInjectorMap(any())).thenReturn(null);
        // isNonReferenceableClass is irrelevant for this path
        when(readOptions.isNonReferenceableClass(any())).thenReturn(false);

        // Create a spy of MapResolver so we can inject our mocks
        MapResolver resolver = Mockito.spy(new MapResolver());

        // Stub the protected helper methods
        doReturn(refTracker).when(resolver).getReferences();
        doReturn(converter).when(resolver).getConverter();
        doReturn(readOptions).when(resolver).getReadOptions();

        // ----- Act -----------------------------------------------------------
        resolver.traverseFields(jsonObj);

        // ----- Assert --------------------------------------------------------
        // The field "a" should now point to targetObj (the resolved reference)
        verify(jsonObj, times(1)).put("a", targetObj);

        // No other modifications – ensure setTarget(null) is called at the end
        verify(jsonObj, times(1)).setTarget(null);

        // Ensure that push() was NOT called because the value was a reference
        verify(resolver, never()).push(any(JsonObject.class));
    }
}
