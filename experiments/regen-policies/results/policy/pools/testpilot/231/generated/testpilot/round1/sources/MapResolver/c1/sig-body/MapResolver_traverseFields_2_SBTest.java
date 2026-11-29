package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code MapResolver#traverseFields(JsonObject)} method.
 * The test verifies that a field value is converted using an {@link Injector}
 * and that the target reference is cleared after processing.
 */
public class MapResolver_traverseFields_2_SBTest {

    /**
     * The test creates a {@link JsonObject} containing a single entry whose
     * right‑hand side is a {@link String}.  An {@link Injector} is supplied for
     * the field name, indicating that the target type is {@link Integer}.  The
     * {@link Converter} mock reports that the conversion is supported and
     * returns the integer value {@code 42}.  After invoking {@code traverseFields}
     * the map entry must contain the converted value and the target must be
     * cleared.
     */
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
        when(injector.getType()).thenReturn(Integer.class);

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

        // concrete MapResolver that supplies the above mocks
        MapResolver resolver = new MapResolver() {
            @Override
            protected ReadOptions getReadOptions() {
                return readOptions;
            }

            @Override
            protected ReferenceTracker getReferences() {
                return refTracker;
            }

            @Override
            protected Converter getConverter() {
                return converter;
            }

            // push is invoked for nested JsonObjects / arrays – no‑op for this test
            @Override
            protected void push(JsonObject obj) {
                // no operation needed
            }
        };

        // ----- Act -----------------------------------------------------------
        resolver.traverseFields(jsonObj);

        // ----- Assert --------------------------------------------------------
        // the field value must have been converted to the Integer 42
        assertEquals("Converted value should be 42", 42, jsonObj.get("num"));
        // after processing the target reference must be cleared
        assertNull("Target should be cleared after traversal", jsonObj.getTarget());
    }
}
