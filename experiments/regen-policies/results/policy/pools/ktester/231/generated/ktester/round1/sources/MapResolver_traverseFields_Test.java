package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import com.cedarsoftware.io.reflect.Injector;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class MapResolver_traverseFields_Test {

    @Mock
    ReadOptions readOptions;

    @Mock
    ReferenceTracker referenceTracker;

    @Mock
    Converter converter;

    TestableMapResolver resolver;

    /**
     * Helper subclass that makes the protected {@code push} method observable.
     */
    private static class TestableMapResolver extends MapResolver {

        final List<JsonObject> pushed = new ArrayList<>();

        TestableMapResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        @Override
        public void push(JsonObject obj) {
            // must be at least as visible as in the superclass
            pushed.add(obj);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        resolver = new TestableMapResolver(readOptions, referenceTracker, converter);
    }

    @Test
    void traverseFields_ArrayRhs_IsPushedAndKeptInMap() {
        // arrange
        Object[] array = new Object[] { "a", "b" };
        JsonObject json = new JsonObject();
        // non‑null target so injectorMap lookup occurs (but we return null)
        json.setTarget(new Object());
        json.put("myArray", array);
        // no injectors needed
        when(readOptions.getDeepInjectorMap(any())).thenReturn(null);
        // act
        resolver.traverseFields(json);
        // assert – the original array stays as the map value
        assertSame(array, json.get("myArray"));
        // assert – a JsonObject representing the array was pushed
        assertEquals(1, resolver.pushed.size());
        JsonObject pushed = resolver.pushed.get(0);
        assertArrayEquals(array, pushed.getItems());
    }

    @Test
    void traverseFields_JsonObjectWithReference_IsReplacedByTrackedObject() {
        // arrange
        JsonObject refJson = new JsonObject();
        // RHS has a @ref
        refJson.setReferenceId(123L);
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("refField", refJson);
        // what the tracker should return
        JsonObject tracked = new JsonObject();
        when(referenceTracker.getOrThrow(123L)).thenReturn(tracked);
        when(readOptions.getDeepInjectorMap(any())).thenReturn(null);
        // act
        resolver.traverseFields(json);
        // assert – the map entry now points to the tracked object
        assertSame(tracked, json.get("refField"));
        // no push should have happened for a reference
        assertTrue(resolver.pushed.isEmpty());
    }

//     @Test
//     void traverseFields_InjectorConversion_IsConvertedViaConverter() {
//         // arrange
//         Injector injector = mock(Injector.class);
//         when(injector.getType()).thenReturn(Integer.class);
//         Map<String, Injector> injectorMap = Collections.singletonMap("num", injector);
//         when(readOptions.getDeepInjectorMap(any())).thenReturn(injectorMap);
//         when(converter.isConversionSupportedFor(String.class, Integer.class)).thenReturn(true);
//         when(converter.convert("5", Integer.class)).thenReturn(5);
//         JsonObject json = new JsonObject();
//         json.setTarget(new Object());
//         json.put("num", "5");
//         // act
//         resolver.traverseFields(json);
//         // assert – the string value was converted to an Integer
//         assertEquals(5, json.get("num"));
//         assertTrue(resolver.pushed.isEmpty());
//     }

//     @Test
//     void traverseFields_EmptyStringForNonStringField_IsConvertedToNull() {
//         // arrange
//         Injector injector = mock(Injector.class);
//         when(injector.getType()).thenReturn(Integer.class);
//         Map<String, Injector> injectorMap = Collections.singletonMap("empty", injector);
//         when(readOptions.getDeepInjectorMap(any())).thenReturn(injectorMap);
//         // conversion not supported for String → Integer
//         when(converter.isConversionSupportedFor(String.class, Integer.class)).thenReturn(false);
//         JsonObject json = new JsonObject();
//         json.setTarget(new Object());
//         // blank string
//         json.put("empty", "   ");
//         // act
//         resolver.traverseFields(json);
//         // assert – blank string is turned into null for a non‑String field
//         assertNull(json.get("empty"));
//         assertTrue(resolver.pushed.isEmpty());
//     }

    @Test
    void traverseFields_NullRhs_IsStoredAsNull() {
        // arrange
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("nothing", null);
        when(readOptions.getDeepInjectorMap(any())).thenReturn(null);
        // act
        resolver.traverseFields(json);
        // assert
        assertTrue(json.containsKey("nothing"));
        assertNull(json.get("nothing"));
    }

    @Test
    void traverseFields_JsonObjectWithoutReference_IsPushedForNestedTraversal() {
        // arrange – a nested JsonObject without @ref
        JsonObject nested = new JsonObject();
        nested.put("x", 5);
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("nested", nested);
        when(readOptions.getDeepInjectorMap(any())).thenReturn(null);
        // act
        resolver.traverseFields(json);
        // assert – the original JsonObject remains as the map value
        assertSame(nested, json.get("nested"));
        // and it was pushed for later traversal
        assertEquals(1, resolver.pushed.size());
        assertSame(nested, resolver.pushed.get(0));
    }

//     @Test
//     void traverseFields_InjectorNonReferenceableClass_ConvertsDirectly() {
//         // arrange – injector for a non‑referenceable type (LocalDate)
//         Injector injector = mock(Injector.class);
//         when(injector.getType()).thenReturn(LocalDate.class);
//         Map<String, Injector> injectorMap = Collections.singletonMap("date", injector);
//         when(readOptions.getDeepInjectorMap(any())).thenReturn(injectorMap);
//         when(readOptions.isNonReferenceableClass(LocalDate.class)).thenReturn(true);
//         JsonObject dateJson = new JsonObject();
//         // raw string value inside JsonObject
//         dateJson.setValue("2023-01-01");
//         JsonObject json = new JsonObject();
//         json.setTarget(new Object());
//         json.put("date", dateJson);
//         // conversion performed by the Converter
//         LocalDate expected = LocalDate.of(2023, 1, 1);
//         when(converter.convert("2023-01-01", LocalDate.class)).thenReturn(expected);
//         // act
//         resolver.traverseFields(json);
//         // assert – field now holds the converted LocalDate and no push occurred
//         assertEquals(expected, json.get("date"));
//         assertTrue(resolver.pushed.isEmpty());
//     }

//     @Test
//     void traverseFields_InjectorConversionSupported_NumericWidening() {
//         // arrange – injector expects Long, RHS is Integer
//         Injector injector = mock(Injector.class);
//         when(injector.getType()).thenReturn(Long.class);
//         Map<String, Injector> injectorMap = Collections.singletonMap("count", injector);
//         when(readOptions.getDeepInjectorMap(any())).thenReturn(injectorMap);
//         when(converter.isConversionSupportedFor(Integer.class, Long.class)).thenReturn(true);
//         when(converter.convert(5, Long.class)).thenReturn(5L);
//         JsonObject json = new JsonObject();
//         json.setTarget(new Object());
//         // Integer RHS
//         json.put("count", 5);
//         // act
//         resolver.traverseFields(json);
//         // assert – value upgraded to Long
//         assertEquals(5L, json.get("count"));
//         assertTrue(resolver.pushed.isEmpty());
//     }

//     @Test
//     void traverseFields_InjectorConversionUnsupported_NonBlankStringRemains() {
//         // arrange – injector expects Boolean, RHS is a non‑blank String
//         Injector injector = mock(Injector.class);
//         when(injector.getType()).thenReturn(Boolean.class);
//         Map<String, Injector> injectorMap = Collections.singletonMap("status", injector);
//         when(readOptions.getDeepInjectorMap(any())).thenReturn(injectorMap);
//         when(converter.isConversionSupportedFor(String.class, Boolean.class)).thenReturn(false);
//         JsonObject json = new JsonObject();
//         json.setTarget(new Object());
//         json.put("status", "ACTIVE");
//         // act
//         resolver.traverseFields(json);
//         // assert – original string stays unchanged
//         assertEquals("ACTIVE", json.get("status"));
//         assertTrue(resolver.pushed.isEmpty());
//     }

    @Test
    void traverseFields_NoInjector_PrimitiveValueUnchanged() {
        // arrange – simple primitive entry with no injector
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("flag", true);
        when(readOptions.getDeepInjectorMap(any())).thenReturn(null);
        // act
        resolver.traverseFields(json);
        // assert – value unchanged
        assertEquals(Boolean.TRUE, json.get("flag"));
        assertTrue(resolver.pushed.isEmpty());
    }

    @Test
    void traverseFields_NullJsonObject_ThrowsNPE() {
        // act & assert
        assertThrows(NullPointerException.class, () -> resolver.traverseFields(null));
    }

    @Test
    void traverseFields_ReadOptionsNull_ThrowsNPE() {
        // arrange – subclass that returns null for getReadOptions()
        MapResolver nullReadOptionsResolver = new MapResolver(null, referenceTracker, converter) {

            @Override
            public ReadOptions getReadOptions() {
                // must be at least as visible as in the superclass
                return null;
            }
        };
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("key", "value");
        // act & assert
        assertThrows(NullPointerException.class, () -> nullReadOptionsResolver.traverseFields(json));
    }

    @Test
    void traverseFields_ReferenceTrackerNull_ThrowsNPE() {
        // arrange – subclass that returns null for getReferences()
        MapResolver nullRefTrackerResolver = new MapResolver(readOptions, null, converter) {

            @Override
            public ReferenceTracker getReferences() {
                // must be at least as visible as in the superclass
                return null;
            }
        };
        JsonObject refJson = new JsonObject();
        refJson.setReferenceId(99L);
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("ref", refJson);
        when(readOptions.getDeepInjectorMap(any())).thenReturn(null);
        // act & assert
        assertThrows(NullPointerException.class, () -> nullRefTrackerResolver.traverseFields(json));
    }

//     @Test
//     void traverseFields_ConverterNull_ThrowsNPE() {
//         // arrange – subclass that returns null for getConverter()
//         MapResolver nullConverterResolver = new MapResolver(readOptions, referenceTracker, null) {
// 
//             @Override
//             public Converter getConverter() {
//                 // must be at least as visible as in the superclass
//                 return null;
//             }
//         };
//         Injector injector = mock(Injector.class);
//         when(injector.getType()).thenReturn(Long.class);
//         Map<String, Injector> injectorMap = Collections.singletonMap("num", injector);
//         when(readOptions.getDeepInjectorMap(any())).thenReturn(injectorMap);
//         JsonObject json = new JsonObject();
//         json.setTarget(new Object());
//         json.put("num", 5);
//         // act & assert
//         assertThrows(NullPointerException.class, () -> nullConverterResolver.traverseFields(json));
//     }

    @Test
    void traverseFields_PrimitiveArrayCastException() {
        // arrange – primitive int[] which cannot be cast to Object[]
        int[] ints = new int[] { 1, 2, 3 };
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("ints", ints);
        when(readOptions.getDeepInjectorMap(any())).thenReturn(null);
        // act & assert
        assertThrows(ClassCastException.class, () -> resolver.traverseFields(json));
    }

    @Test
    void traverseFields_MissingReferenceThrowsRuntimeException() {
        // arrange – reference id not present in tracker
        JsonObject refJson = new JsonObject();
        refJson.setReferenceId(123L);
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("ref", refJson);
        when(readOptions.getDeepInjectorMap(any())).thenReturn(null);
        when(referenceTracker.getOrThrow(123L)).thenThrow(new RuntimeException("Reference not found"));
        // act & assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.traverseFields(json));
        assertEquals("Reference not found", ex.getMessage());
    }

    @Test
    void traverseFields_InjectorWithNullType_ThrowsNPE() {
        // arrange – injector returns null for getType()
        Injector injector = mock(Injector.class);
        when(injector.getType()).thenReturn(null);
        Map<String, Injector> injectorMap = Collections.singletonMap("unknown", injector);
        when(readOptions.getDeepInjectorMap(any())).thenReturn(injectorMap);
        JsonObject json = new JsonObject();
        json.setTarget(new Object());
        json.put("unknown", "value");
        // act & assert
        assertThrows(NullPointerException.class, () -> resolver.traverseFields(json));
    }
}