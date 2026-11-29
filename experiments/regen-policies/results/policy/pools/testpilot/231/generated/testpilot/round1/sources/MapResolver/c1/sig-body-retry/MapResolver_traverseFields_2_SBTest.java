package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code MapResolver#traverseFields(JsonObject)} method.
 * The test verifies that a field value is converted using an {@link Injector}
 * and that the target reference is cleared after processing.
 */
public class MapResolver_traverseFields_2_SBTest {

    @Test
    public void testTraverseFields() {
        // ----- Arrange -------------------------------------------------------
        // a dummy target object – its class is used to look up the injector map
        Object target = new Object();

        // the JsonObject that will be traversed
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(target);
        jsonObj.put("num", "123");               // RHS that needs conversion

        // mock Injector – reports the desired field type
        Injector injector = mock(Injector.class);
        // getType() returns Class<?>, so we cast the concrete class
        when(injector.getType()).thenReturn((Class<?>) Integer.class);

        // injector map returned by the mocked ReadOptions
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("num", injector);

        // mock ReadOptions
        ReadOptions readOptions = mock(ReadOptions.class);
        when(readOptions.getDeepInjectorMap(target.getClass())).thenReturn(injectorMap);
        // non‑referenceable check is not relevant for this test
        when(readOptions.isNonReferenceableClass(any())).thenReturn(false);

        // mock Converter – performs the conversion
        Converter converter = mock(Converter.class);
        when(converter.isConversionSupportedFor(String.class, Integer.class)).thenReturn(true);
        when(converter.convert("123", Integer.class)).thenReturn(42);

        // mock ReferenceTracker – not used in this scenario
        ReferenceTracker refTracker = mock(ReferenceTracker.class);

        // concrete MapResolver that supplies the above mocks via its constructor
        MapResolver resolver = new MapResolver(readOptions, refTracker, converter);

        // ----- Act -----------------------------------------------------------
        resolver.traverseFields(jsonObj);

        // ----- Assert --------------------------------------------------------
        // the field value must have been converted to the Integer 42
        assertEquals("Converted value should be 42", Integer.valueOf(42), jsonObj.get("num"));
        // after processing the target reference must be cleared
        assertNull("Target should be cleared after traversal", jsonObj.getTarget());
    }
}
