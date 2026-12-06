package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.io.reflect.Injector;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;

@ExtendWith(MockitoExtension.class)
class ObjectResolver_traverseFields_Test {

    @Mock
    private ReadOptions mockReadOptions;

    @Mock
    private ReferenceTracker mockReferenceTracker;

    @Mock
    private Converter mockConverter;

    @Mock
    private JsonObject mockJsonObject;

    @Mock
    private Injector mockInjector;

    @Mock
//     private ObjectResolver.MissingFieldHandler // inner interface, assumed name
    mockMissingFieldHandler;

    private ObjectResolver resolver;

    /**
     * Concrete subclass exposing the protected constructor of {@link ObjectResolver}.
     */
    private static class TestObjectResolver extends ObjectResolver {

        TestObjectResolver(ReadOptions readOptions, ReferenceTracker references, Converter converter) {
            super(readOptions, references, converter);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete resolver instance that we can spy on.
        resolver = spy(new TestObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        clearInvocations(mockReadOptions, mockReferenceTracker, mockConverter, mockJsonObject, mockInjector, mockMissingFieldHandler, resolver);
    }

    /**
     * Verify that {@code assignField} is called when an {@link Injector} is present for a key.
     */
    @Test
    void traverseFields_callsAssignFieldWhenInjectorPresent() {
        // -------------------------------------------------
        // given
        // -------------------------------------------------
        when(mockJsonObject.isFinished()).thenReturn(false);
        doNothing().when(mockJsonObject).setFinished();
        Object dummyTarget = new Object();
        when(mockJsonObject.getTarget()).thenReturn(dummyTarget);
        Map<Object, Object> entryMap = new HashMap<>();
        entryMap.put("myField", "value");
        when(mockJsonObject.entrySet()).thenReturn(entryMap.entrySet());
        Map<String, Injector> injectorMap = Collections.singletonMap("myField", mockInjector);
        when(mockReadOptions.getDeepInjectorMap(dummyTarget.getClass())).thenReturn(injectorMap);
        // -------------------------------------------------
        // when
        // -------------------------------------------------
        resolver.traverseFields(mockJsonObject);
        // -------------------------------------------------
        // then
        // -------------------------------------------------
        verify(mockJsonObject).setFinished();
        verify(resolver, times(1)).assignField(eq(mockJsonObject), eq(mockInjector), eq("value"));
        verify(resolver, never()).handleMissingField(any(), any(), anyString());
    }

    /**
     * Verify that {@code handleMissingField} is called when no injector is found
     * and a missing‑field handler is configured.
     */
    @Test
    void traverseFields_callsHandleMissingFieldWhenInjectorMissingAndHandlerPresent() {
        // -------------------------------------------------
        // given
        // -------------------------------------------------
        when(mockJsonObject.isFinished()).thenReturn(false);
        doNothing().when(mockJsonObject).setFinished();
        Object dummyTarget = new Object();
        when(mockJsonObject.getTarget()).thenReturn(dummyTarget);
        Map<Object, Object> entryMap = new HashMap<>();
        entryMap.put("unknownField", "someValue");
        when(mockJsonObject.entrySet()).thenReturn(entryMap.entrySet());
        when(mockReadOptions.getDeepInjectorMap(dummyTarget.getClass())).thenReturn(Collections.emptyMap());
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(mockMissingFieldHandler);
        // -------------------------------------------------
        // when
        // -------------------------------------------------
        resolver.traverseFields(mockJsonObject);
        // -------------------------------------------------
        // then
        // -------------------------------------------------
        verify(mockJsonObject).setFinished();
        verify(resolver, never()).assignField(any(), any(), any());
        verify(resolver, times(1)).handleMissingField(eq(mockJsonObject), eq("someValue"), eq("unknownField"));
    }

    /**
     * Verify that the method returns immediately when the JsonObject is already finished.
     */
    @Test
    void traverseFields_returnsEarlyIfAlreadyFinished() {
        // -------------------------------------------------
        // given
        // -------------------------------------------------
        when(mockJsonObject.isFinished()).thenReturn(true);
        // -------------------------------------------------
        // when
        // -------------------------------------------------
        resolver.traverseFields(mockJsonObject);
        // -------------------------------------------------
        // then
        // -------------------------------------------------
        verify(mockJsonObject, never()).setFinished();
        verify(mockJsonObject, never()).getTarget();
        verify(mockReadOptions, never()).getDeepInjectorMap(any());
        verify(resolver, never()).assignField(any(), any(), any());
        verify(resolver, never()).handleMissingField(any(), any(), anyString());
    }

    @Test
    void traverseFields_noInjectorAndNoMissingHandler() {
        when(mockJsonObject.isFinished()).thenReturn(false);
        doNothing().when(mockJsonObject).setFinished();
        Object dummyTarget = new Object();
        when(mockJsonObject.getTarget()).thenReturn(dummyTarget);
        Map<Object, Object> entryMap = new HashMap<>();
        entryMap.put("ignoredField", "x");
        when(mockJsonObject.entrySet()).thenReturn(entryMap.entrySet());
        when(mockReadOptions.getDeepInjectorMap(dummyTarget.getClass())).thenReturn(Collections.emptyMap());
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(null);
        resolver.traverseFields(mockJsonObject);
        verify(mockJsonObject).setFinished();
        verify(resolver, never()).assignField(any(), any(), any());
        verify(resolver, never()).handleMissingField(any(), any(), anyString());
    }

    @Test
    void traverseFields_multipleEntriesCoverAllBranches() {
        when(mockJsonObject.isFinished()).thenReturn(false);
        doNothing().when(mockJsonObject).setFinished();
        Object dummyTarget = new Object();
        when(mockJsonObject.getTarget()).thenReturn(dummyTarget);
        Map<Object, Object> entryMap = new LinkedHashMap<>();
        // injector present
        entryMap.put("field1", "v1");
        // injector missing, handler present
        entryMap.put("field2", "v2");
        // injector missing, handler absent
        entryMap.put("field3", "v3");
        when(mockJsonObject.entrySet()).thenReturn(entryMap.entrySet());
        Map<String, Injector> injectorMap = Collections.singletonMap("field1", mockInjector);
        when(mockReadOptions.getDeepInjectorMap(dummyTarget.getClass())).thenReturn(injectorMap);
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(mockMissingFieldHandler);
        resolver.traverseFields(mockJsonObject);
        verify(mockJsonObject).setFinished();
        verify(resolver).assignField(eq(mockJsonObject), eq(mockInjector), eq("v1"));
        verify(resolver).handleMissingField(eq(mockJsonObject), eq("v2"), eq("field2"));
        verify(resolver, never()).assignField(eq(mockJsonObject), any(), eq("v3"));
        verify(resolver, never()).handleMissingField(eq(mockJsonObject), eq("v3"), anyString());
    }

    @Test
    void traverseFields_emptyEntrySet() {
        when(mockJsonObject.isFinished()).thenReturn(false);
        doNothing().when(mockJsonObject).setFinished();
        Object dummyTarget = new Object();
        when(mockJsonObject.getTarget()).thenReturn(dummyTarget);
        when(mockJsonObject.entrySet()).thenReturn(Collections.emptySet());
        when(mockReadOptions.getDeepInjectorMap(dummyTarget.getClass())).thenReturn(Collections.emptyMap());
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(null);
        resolver.traverseFields(mockJsonObject);
        verify(mockJsonObject).setFinished();
        verify(resolver, never()).assignField(any(), any(), any());
        verify(resolver, never()).handleMissingField(any(), any(), anyString());
    }

    @Test
    void traverseFields_nullTargetThrowsNPE() {
        when(mockJsonObject.isFinished()).thenReturn(false);
        doNothing().when(mockJsonObject).setFinished();
        when(mockJsonObject.getTarget()).thenReturn(null);
        when(mockJsonObject.entrySet()).thenReturn((Set) Collections.singletonMap("any", "value").entrySet());
        assertThrows(NullPointerException.class, () -> resolver.traverseFields(mockJsonObject));
    }

    @Test
    void traverseFields_nullKeyLeadsToClassCastException() {
        when(mockJsonObject.isFinished()).thenReturn(false);
        doNothing().when(mockJsonObject).setFinished();
        Object dummyTarget = new Object();
        when(mockJsonObject.getTarget()).thenReturn(dummyTarget);
        Map<Object, Object> entryMap = new HashMap<>();
        // non‑String key
        entryMap.put(123, "val");
        when(mockJsonObject.entrySet()).thenReturn(entryMap.entrySet());
        when(mockReadOptions.getDeepInjectorMap(dummyTarget.getClass())).thenReturn(Collections.emptyMap());
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(null);
        assertThrows(ClassCastException.class, () -> resolver.traverseFields(mockJsonObject));
    }

    @Test
    void traverseFields_nullValueWithInjector() {
        when(mockJsonObject.isFinished()).thenReturn(false);
        doNothing().when(mockJsonObject).setFinished();
        Object dummyTarget = new Object();
        when(mockJsonObject.getTarget()).thenReturn(dummyTarget);
        Map<Object, Object> entryMap = new HashMap<>();
        entryMap.put("fieldA", null);
        when(mockJsonObject.entrySet()).thenReturn(entryMap.entrySet());
        Map<String, Injector> injectorMap = Collections.singletonMap("fieldA", mockInjector);
        when(mockReadOptions.getDeepInjectorMap(dummyTarget.getClass())).thenReturn(injectorMap);
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(null);
        resolver.traverseFields(mockJsonObject);
        verify(resolver).assignField(eq(mockJsonObject), eq(mockInjector), isNull());
        verify(resolver, never()).handleMissingField(any(), any(), anyString());
    }

    @Test
    void traverseFields_assignFieldExceptionPropagates() {
        when(mockJsonObject.isFinished()).thenReturn(false);
        doNothing().when(mockJsonObject).setFinished();
        Object dummyTarget = new Object();
        when(mockJsonObject.getTarget()).thenReturn(dummyTarget);
        Map<Object, Object> entryMap = new HashMap<>();
        entryMap.put("fieldB", "valueB");
        when(mockJsonObject.entrySet()).thenReturn(entryMap.entrySet());
        Map<String, Injector> injectorMap = Collections.singletonMap("fieldB", mockInjector);
        when(mockReadOptions.getDeepInjectorMap(dummyTarget.getClass())).thenReturn(injectorMap);
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(null);
        doThrow(new RuntimeException("assign failure")).when(resolver).assignField(eq(mockJsonObject), eq(mockInjector), eq("valueB"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resolver.traverseFields(mockJsonObject));
        assertEquals("assign failure", ex.getMessage());
    }

    @Test
    void traverseFields_handleMissingFieldExceptionPropagates() {
        when(mockJsonObject.isFinished()).thenReturn(false);
        doNothing().when(mockJsonObject).setFinished();
        Object dummyTarget = new Object();
        when(mockJsonObject.getTarget()).thenReturn(dummyTarget);
        Map<Object, Object> entryMap = new HashMap<>();
        entryMap.put("unknown", 42);
        when(mockJsonObject.entrySet()).thenReturn(entryMap.entrySet());
        when(mockReadOptions.getDeepInjectorMap(dummyTarget.getClass())).thenReturn(Collections.emptyMap());
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(mockMissingFieldHandler);
        doThrow(new IllegalStateException("missing field error")).when(resolver).handleMissingField(eq(mockJsonObject), eq(42), eq("unknown"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> resolver.traverseFields(mockJsonObject));
        assertEquals("missing field error", ex.getMessage());
    }

    @Test
    void traverseFields_nullReadOptionsThrowsNPE() {
        when(mockJsonObject.isFinished()).thenReturn(false);
        doNothing().when(mockJsonObject).setFinished();
        Object dummyTarget = new Object();
        when(mockJsonObject.getTarget()).thenReturn(dummyTarget);
        when(mockJsonObject.entrySet()).thenReturn((Set) Collections.singletonMap("k", "v").entrySet());
        // stub getReadOptions() to return null
        doReturn(null).when(resolver).getReadOptions();
        assertThrows(NullPointerException.class, () -> resolver.traverseFields(mockJsonObject));
    }

    @Test
    void traverseFields_nullInjectorMapThrowsNPE() {
        when(mockJsonObject.isFinished()).thenReturn(false);
        doNothing().when(mockJsonObject).setFinished();
        Object dummyTarget = new Object();
        when(mockJsonObject.getTarget()).thenReturn(dummyTarget);
        Map<Object, Object> entryMap = new HashMap<>();
        entryMap.put("fieldX", "valueX");
        when(mockJsonObject.entrySet()).thenReturn(entryMap.entrySet());
        // Deep injector map returns null
        when(mockReadOptions.getDeepInjectorMap(dummyTarget.getClass())).thenReturn(null);
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> resolver.traverseFields(mockJsonObject));
    }

    @Test
    void traverseFields_nullEntrySetThrowsNPE() {
        when(mockJsonObject.isFinished()).thenReturn(false);
        doNothing().when(mockJsonObject).setFinished();
        when(mockJsonObject.getTarget()).thenReturn(new Object());
        when(mockJsonObject.entrySet()).thenReturn(null);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(Collections.emptyMap());
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> resolver.traverseFields(mockJsonObject));
    }

    @Test
    void traverseFields_nullEntryObjectThrowsNPE() {
        when(mockJsonObject.isFinished()).thenReturn(false);
        doNothing().when(mockJsonObject).setFinished();
        when(mockJsonObject.getTarget()).thenReturn(new Object());
        @SuppressWarnings("unchecked")
        Set<Map.Entry<Object, Object>> mockSet = mock(Set.class);
        @SuppressWarnings("unchecked")
        Iterator<Map.Entry<Object, Object>> mockIter = mock(Iterator.class);
        when(mockIter.hasNext()).thenReturn(true).thenReturn(false);
        when(mockIter.next()).thenReturn(null);
        when(mockSet.iterator()).thenReturn(mockIter);
        when(mockJsonObject.entrySet()).thenReturn(mockSet);
        when(mockReadOptions.getDeepInjectorMap(any())).thenReturn(Collections.emptyMap());
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> resolver.traverseFields(mockJsonObject));
    }
}