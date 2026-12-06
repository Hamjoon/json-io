package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.io.JsonReader.MissingFieldHandler;

@ExtendWith(MockitoExtension.class)
class ObjectResolver_traverseFields_Test {

    /**
     * Dependencies that ObjectResolver needs
     */
    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferenceTracker;

    @Mock
    Converter mockConverter;

    // real instance
    TestObjectResolver resolver;

    // spy used to verify protected calls
    TestObjectResolver spyResolver;

    /**
     * The class under test (a concrete subclass that simply forwards the protected ctor)
     */
    static class TestObjectResolver extends ObjectResolver {

        TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        // expose traverseFields for clarity (method already public in ObjectResolver)
        @Override
        public void traverseFields(final JsonObject jsonObj) {
            super.traverseFields(jsonObj);
        }
    }

    /* --------------------------------------------------------------
     * 8. Class‑specific injector map – correct class used for lookup
     * -------------------------------------------------------------- */
    static class SuperClass {
    }

    static class SubClass extends SuperClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a real resolver and then spy it
        resolver = new TestObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        spyResolver = spy(resolver);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference
        reset(mockReadOptions, mockReferenceTracker, mockConverter);
    }

    @Test
    void traverseFields_callsAssignFieldWhenInjectorPresent() {
        // ----- given -----
        // a dummy target object
        Object dummyTarget = new Object();
        // mock JsonObject
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(dummyTarget);
        // a simple map that represents the JSON fields
        Map<Object, Object> jsonMap = new HashMap<>();
        jsonMap.put("field1", "rhsValue");
        when(jsonObj.entrySet()).thenReturn(jsonMap.entrySet());
        // injector that should be returned for "field1"
        Injector mockInjector = mock(Injector.class);
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("field1", mockInjector);
        when(mockReadOptions.getDeepInjectorMap(dummyTarget.getClass())).thenReturn(injectorMap);
        // no missing‑field handler
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(null);
        // ----- when -----
        spyResolver.traverseFields(jsonObj);
        // ----- then -----
        // verify that assignField was invoked exactly once with the expected arguments
        verify(spyResolver, times(1)).assignField(eq(jsonObj), eq(mockInjector), eq("rhsValue"));
        // ensure that handleMissingField was never called
        verify(spyResolver, never()).handleMissingField(any(), any(), anyString());
    }

    @Test
    void traverseFields_callsHandleMissingFieldWhenNoInjectorAndHandlerPresent() {
        // ----- given -----
        Object dummyTarget = new Object();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(dummyTarget);
        Map<Object, Object> jsonMap = new HashMap<>();
        jsonMap.put("unknownField", "someValue");
        when(jsonObj.entrySet()).thenReturn(jsonMap.entrySet());
        // No injector for the key
        when(mockReadOptions.getDeepInjectorMap(dummyTarget.getClass())).thenReturn(Collections.emptyMap());
        // Provide a dummy missing‑field handler (type is MissingFieldHandler)
        MissingFieldHandler dummyMissingHandler = mock(MissingFieldHandler.class);
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(dummyMissingHandler);
        // ----- when -----
        spyResolver.traverseFields(jsonObj);
        // ----- then -----
        // verify that handleMissingField was called with the correct parameters
        verify(spyResolver, times(1)).handleMissingField(eq(jsonObj), eq("someValue"), eq("unknownField"));
        // ensure that assignField was never called
        verify(spyResolver, never()).assignField(any(), any(), any());
    }

    /* --------------------------------------------------------------
     * 1. Injector present – assignField is invoked (single entry)
     * -------------------------------------------------------------- */
    @Test
    void traverseFields_callsAssignFieldWhenInjectorPresent_singleEntry() {
        // given
        Object target = new Object();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        Map<Object, Object> map = new HashMap<>();
        map.put("name", "John");
        when(jsonObj.entrySet()).thenReturn(map.entrySet());
        Injector injector = mock(Injector.class);
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("name", injector);
        when(mockReadOptions.getDeepInjectorMap(target.getClass())).thenReturn(injectorMap);
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(null);
        // when
        spyResolver.traverseFields(jsonObj);
        // then
        verify(spyResolver, times(1)).assignField(eq(jsonObj), eq(injector), eq("John"));
        verify(spyResolver, never()).handleMissingField(any(), any(), anyString());
    }

    /* --------------------------------------------------------------
     * 2. Multiple injectors – assignField invoked for each entry
     * -------------------------------------------------------------- */
    @Test
    void traverseFields_callsAssignFieldMultipleInjectors() {
        // given
        Object target = new Object();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        // preserve order for readability
        Map<Object, Object> map = new LinkedHashMap<>();
        map.put("id", 1);
        map.put("active", true);
        when(jsonObj.entrySet()).thenReturn(map.entrySet());
        Injector idInjector = mock(Injector.class);
        Injector activeInjector = mock(Injector.class);
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("id", idInjector);
        injectorMap.put("active", activeInjector);
        when(mockReadOptions.getDeepInjectorMap(target.getClass())).thenReturn(injectorMap);
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(null);
        // when
        spyResolver.traverseFields(jsonObj);
        // then
        verify(spyResolver).assignField(eq(jsonObj), eq(idInjector), eq(1));
        verify(spyResolver).assignField(eq(jsonObj), eq(activeInjector), eq(true));
        verify(spyResolver, never()).handleMissingField(any(), any(), anyString());
    }

    /* --------------------------------------------------------------
     * 3. Empty JsonObject – no assign or missing handling
     * -------------------------------------------------------------- */
    @Test
    void traverseFields_emptyJsonObject_noDelegation() {
        // given
        Object target = new Object();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.entrySet()).thenReturn(Collections.emptySet());
        when(mockReadOptions.getDeepInjectorMap(target.getClass())).thenReturn(Collections.emptyMap());
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(null);
        // when
        spyResolver.traverseFields(jsonObj);
        // then
        verify(spyResolver, never()).assignField(any(), any(), any());
        verify(spyResolver, never()).handleMissingField(any(), any(), anyString());
    }

    /* --------------------------------------------------------------
     * 4. Injector absent, missingFieldHandler present – handleMissingField invoked
     * -------------------------------------------------------------- */
    @Test
    void traverseFields_missingHandlerInvokedWhenNoInjector() {
        // given
        Object target = new Object();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        Map<Object, Object> map = new HashMap<>();
        map.put("age", 30);
        when(jsonObj.entrySet()).thenReturn(map.entrySet());
        when(mockReadOptions.getDeepInjectorMap(target.getClass())).thenReturn(Collections.emptyMap());
        // the actual type is irrelevant for this test
        MissingFieldHandler missingHandler = mock(MissingFieldHandler.class);
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(missingHandler);
        // when
        spyResolver.traverseFields(jsonObj);
        // then
        verify(spyResolver, times(1)).handleMissingField(eq(jsonObj), eq(30), eq("age"));
        verify(spyResolver, never()).assignField(any(), any(), any());
    }

    /* --------------------------------------------------------------
     * 5. Injector absent, missingFieldHandler absent – entry ignored
     * -------------------------------------------------------------- */
    @Test
    void traverseFields_entryIgnoredWhenNoInjectorAndNoMissingHandler() {
        // given
        Object target = new Object();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        Map<Object, Object> map = new HashMap<>();
        map.put("x", 1);
        map.put("y", 2);
        when(jsonObj.entrySet()).thenReturn(map.entrySet());
        when(mockReadOptions.getDeepInjectorMap(target.getClass())).thenReturn(Collections.emptyMap());
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(null);
        // when
        spyResolver.traverseFields(jsonObj);
        // then
        verify(spyResolver, never()).assignField(any(), any(), any());
        verify(spyResolver, never()).handleMissingField(any(), any(), anyString());
    }

    /* --------------------------------------------------------------
     * 6. Mixed scenario – some injectors, some missing fields
     * -------------------------------------------------------------- */
    @Test
    void traverseFields_mixedScenario() {
        // given
        Object target = new Object();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        Map<Object, Object> map = new LinkedHashMap<>();
        map.put("a", "alpha");
        map.put("b", "beta");
        map.put("c", "gamma");
        when(jsonObj.entrySet()).thenReturn(map.entrySet());
        Injector aInjector = mock(Injector.class);
        Injector cInjector = mock(Injector.class);
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("a", aInjector);
        injectorMap.put("c", cInjector);
        // key "b" intentionally missing
        when(mockReadOptions.getDeepInjectorMap(target.getClass())).thenReturn(injectorMap);
        MissingFieldHandler missingHandler = mock(MissingFieldHandler.class);
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(missingHandler);
        // when
        spyResolver.traverseFields(jsonObj);
        // then
        verify(spyResolver).assignField(eq(jsonObj), eq(aInjector), eq("alpha"));
        verify(spyResolver).assignField(eq(jsonObj), eq(cInjector), eq("gamma"));
        verify(spyResolver, times(1)).handleMissingField(eq(jsonObj), eq("beta"), eq("b"));
        verify(spyResolver, never()).assignField(eq(jsonObj), any(), eq("beta"));
    }

    /* --------------------------------------------------------------
     * 7. Injector map returns null for a key – treated as missing field
     * -------------------------------------------------------------- */
    @Test
    void traverseFields_nullInjectorTreatedAsMissing() {
        // given
        Object target = new Object();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        Map<Object, Object> map = new HashMap<>();
        map.put("z", "zulu");
        when(jsonObj.entrySet()).thenReturn(map.entrySet());
        Map<String, Injector> injectorMap = new HashMap<>();
        // explicit null entry
        injectorMap.put("z", null);
        when(mockReadOptions.getDeepInjectorMap(target.getClass())).thenReturn(injectorMap);
        MissingFieldHandler missingHandler = mock(MissingFieldHandler.class);
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(missingHandler);
        // when
        spyResolver.traverseFields(jsonObj);
        // then
        verify(spyResolver, never()).assignField(any(), any(), any());
        verify(spyResolver, times(1)).handleMissingField(eq(jsonObj), eq("zulu"), eq("z"));
    }

    @Test
    void traverseFields_usesRuntimeClassForInjectorLookup() {
        // given
        SubClass target = new SubClass();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        Map<Object, Object> map = new HashMap<>();
        map.put("subField", "value");
        when(jsonObj.entrySet()).thenReturn(map.entrySet());
        Injector subInjector = mock(Injector.class);
        Map<String, Injector> subMap = new HashMap<>();
        subMap.put("subField", subInjector);
        when(mockReadOptions.getDeepInjectorMap(SubClass.class)).thenReturn(subMap);
        // ensure a different map would be returned for SuperClass (not used)
        when(mockReadOptions.getDeepInjectorMap(SuperClass.class)).thenReturn(Collections.emptyMap());
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(null);
        // when
        spyResolver.traverseFields(jsonObj);
        // then
        verify(mockReadOptions, times(1)).getDeepInjectorMap(eq(SubClass.class));
        verify(mockReadOptions, never()).getDeepInjectorMap(eq(SuperClass.class));
        verify(spyResolver).assignField(eq(jsonObj), eq(subInjector), eq("value"));
        verify(spyResolver, never()).handleMissingField(any(), any(), anyString());
    }

    /* --------------------------------------------------------------
     * 9. Null jsonObj – NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void traverseFields_nullJsonObject_throwsNPE() {
        assertThrows(NullPointerException.class, () -> spyResolver.traverseFields(null));
    }

    /* --------------------------------------------------------------
     * 10. Null target – NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void traverseFields_nullTarget_throwsNPE() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(null);
        when(jsonObj.entrySet()).thenReturn(Collections.emptySet());
        assertThrows(NullPointerException.class, () -> spyResolver.traverseFields(jsonObj));
    }

    /* --------------------------------------------------------------
     * 11. Null entrySet – NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void traverseFields_nullEntrySet_throwsNPE() {
        Object target = new Object();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.entrySet()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> spyResolver.traverseFields(jsonObj));
    }

    /* --------------------------------------------------------------
     * 12. Null readOptions – NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void traverseFields_nullReadOptions_throwsNPE() {
        // Build a resolver with a null ReadOptions
        TestObjectResolver resolverWithNullRO = new TestObjectResolver(null, mockReferenceTracker, mockConverter);
        TestObjectResolver spy = spy(resolverWithNullRO);
        Object target = new Object();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        when(jsonObj.entrySet()).thenReturn(Collections.emptySet());
        assertThrows(NullPointerException.class, () -> spy.traverseFields(jsonObj));
    }

    /* --------------------------------------------------------------
     * 13. Null injectorMap – NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void traverseFields_nullInjectorMap_throwsNPE() {
        Object target = new Object();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        Map<Object, Object> map = new HashMap<>();
        map.put("field", "value");
        when(jsonObj.entrySet()).thenReturn(map.entrySet());
        when(mockReadOptions.getDeepInjectorMap(target.getClass())).thenReturn(null);
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> spyResolver.traverseFields(jsonObj));
    }

    /* --------------------------------------------------------------
     * 14. Non‑String key – ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void traverseFields_nonStringKey_throwsClassCastException() {
        Object target = new Object();
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.getTarget()).thenReturn(target);
        // Create an entry with an Integer key
        Map<Object, Object> map = new HashMap<>();
        map.put(42, "answer");
        when(jsonObj.entrySet()).thenReturn(map.entrySet());
        // Provide a non‑null injector map to avoid NPE before the cast
        when(mockReadOptions.getDeepInjectorMap(target.getClass())).thenReturn(Collections.emptyMap());
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(null);
        assertThrows(ClassCastException.class, () -> spyResolver.traverseFields(jsonObj));
    }
}