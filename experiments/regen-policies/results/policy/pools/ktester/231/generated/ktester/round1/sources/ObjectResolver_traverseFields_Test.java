package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonReader.MissingFieldHandler;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Unit‑tests for {@link ObjectResolver#traverseFields(JsonObject)}.
 */
@ExtendWith(MockitoExtension.class)
class ObjectResolver_traverseFields_Test {

    /* --------------------------------------------------------------------- */
    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferenceTracker;

    @Mock
    Converter mockConverter;

    @Mock
    JsonObject mockJsonObject;

    @Mock
    Injector mockInjector;

    @Mock
    MissingFieldHandler mockMissingFieldHandler;

    /**
     * Spy of the resolver under test – allows verification of protected calls.
     */
    TestObjectResolver resolverSpy;

    /**
     * Concrete subclass that simply forwards the protected constructor.
     */
    static class TestObjectResolver extends ObjectResolver {
        TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for every test case.
        resolverSpy = Mockito.spy(new TestObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to avoid cross‑test contamination.
        Mockito.clearInvocations(mockReadOptions, mockReferenceTracker, mockConverter,
                mockJsonObject, mockInjector, mockMissingFieldHandler, resolverSpy);
    }

    /**
     * Builds a simple map that will be returned by {@code JsonObject.entrySet()}.
     */
    private Map<Object, Object> buildJsonMap(Object... keyValues) {
        Map<Object, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        return map;
    }

    @Test
    void traverseFields_assignsInjectorAndHandlesMissingField() {
        // -----------------------------------------------------------------
        // GIVEN
        // -----------------------------------------------------------------
        Mockito.when(mockJsonObject.isFinished()).thenReturn(false);
        Object target = new Object();
        Mockito.when(mockJsonObject.getTarget()).thenReturn(target);

        // Map entries: one with an injector, one without.
        Map<Object, Object> jsonMap = buildJsonMap("hasInjector", "value1", "noInjector", "value2");
        Mockito.when(mockJsonObject.entrySet()).thenReturn(jsonMap.entrySet());

        // Injector map returned by ReadOptions
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("hasInjector", mockInjector);
        Mockito.when(mockReadOptions.getDeepInjectorMap(target.getClass())).thenReturn(injectorMap);

        // Missing‑field handler is present
        Mockito.when(mockReadOptions.getMissingFieldHandler()).thenReturn(mockMissingFieldHandler);

        // -----------------------------------------------------------------
        // WHEN
        // -----------------------------------------------------------------
        resolverSpy.traverseFields(mockJsonObject);

        // -----------------------------------------------------------------
        // THEN
        // -----------------------------------------------------------------
        Mockito.verify(mockJsonObject).setFinished();
        Mockito.verify(resolverSpy).assignField(Mockito.eq(mockJsonObject), Mockito.eq(mockInjector), Mockito.eq("value1"));
        Mockito.verify(resolverSpy).handleMissingField(Mockito.eq(mockJsonObject), Mockito.eq("value2"), Mockito.eq("noInjector"));
        Mockito.verifyNoMoreInteractions(resolverSpy);
    }

    @Test
    void traverseFields_ignoresEntryWhenNoInjectorAndNoMissingHandler() {
        // -----------------------------------------------------------------
        // GIVEN
        // -----------------------------------------------------------------
        Mockito.when(mockJsonObject.isFinished()).thenReturn(false);
        Object target = new Object();
        Mockito.when(mockJsonObject.getTarget()).thenReturn(target);

        // Single entry without an injector.
        Map<Object, Object> jsonMap = buildJsonMap("field", "someValue");
        Mockito.when(mockJsonObject.entrySet()).thenReturn(jsonMap.entrySet());

        // Empty injector map.
        Mockito.when(mockReadOptions.getDeepInjectorMap(target.getClass())).thenReturn(Collections.emptyMap());

        // Missing‑field handler is null.
        Mockito.when(mockReadOptions.getMissingFieldHandler()).thenReturn(null);

        // -----------------------------------------------------------------
        // WHEN
        // -----------------------------------------------------------------
        resolverSpy.traverseFields(mockJsonObject);

        // -----------------------------------------------------------------
        // THEN
        // -----------------------------------------------------------------
        Mockito.verify(mockJsonObject).setFinished();
        Mockito.verify(resolverSpy, Mockito.never()).assignField(Mockito.any(), Mockito.any(), Mockito.any());
        Mockito.verify(resolverSpy, Mockito.never()).handleMissingField(Mockito.any(), Mockito.any(), Mockito.any());
        Mockito.verifyNoMoreInteractions(resolverSpy);
    }

    @Test
    void traverseFields_returnsImmediatelyIfJsonObjectAlreadyFinished() {
        // -----------------------------------------------------------------
        // GIVEN
        // -----------------------------------------------------------------
        Mockito.when(mockJsonObject.isFinished()).thenReturn(true);

        // -----------------------------------------------------------------
        // WHEN
        // -----------------------------------------------------------------
        resolverSpy.traverseFields(mockJsonObject);

        // -----------------------------------------------------------------
        // THEN
        // -----------------------------------------------------------------
        Mockito.verify(mockJsonObject, Mockito.never()).setFinished();
        Mockito.verifyNoInteractions(mockReadOptions, mockJsonObject);
        Mockito.verifyNoMoreInteractions(resolverSpy);
    }

    @Test
    void traverseFields_nullJsonObject_throwsNullPointerException() {
        Assertions.assertThrows(NullPointerException.class,
                () -> resolverSpy.traverseFields(null),
                "Calling traverseFields with a null JsonObject should throw NPE");
    }

    @Test
    void traverseFields_targetIsNull_throwsNullPointerException() {
        // GIVEN
        Mockito.when(mockJsonObject.isFinished()).thenReturn(false);
        Mockito.when(mockJsonObject.getTarget()).thenReturn(null);
        // entrySet can be empty – we never reach it because NPE occurs earlier.
        Mockito.when(mockJsonObject.entrySet()).thenReturn(Collections.emptyMap().entrySet());

        // WHEN / THEN
        Assertions.assertThrows(NullPointerException.class,
                () -> resolverSpy.traverseFields(mockJsonObject),
                "jsonObj.getTarget() returns null; invoking javaMate.getClass() should NPE");
    }

    @Test
    void traverseFields_entrySetIsNull_throwsNullPointerException() {
        // GIVEN
        Mockito.when(mockJsonObject.isFinished()).thenReturn(false);
        Object target = new Object();
        Mockito.when(mockJsonObject.getTarget()).thenReturn(target);
        // <-- null entry set
        Mockito.when(mockJsonObject.entrySet()).thenReturn(null);
        // Provide a valid ReadOptions so the NPE originates from entrySet.
        Mockito.doReturn(mockReadOptions).when(resolverSpy).getReadOptions();
        Mockito.when(mockReadOptions.getDeepInjectorMap(target.getClass())).thenReturn(Collections.emptyMap());

        // WHEN / THEN
        Assertions.assertThrows(NullPointerException.class,
                () -> resolverSpy.traverseFields(mockJsonObject),
                "jsonObj.entrySet() returns null; iterator() call should NPE");
    }

    @Test
    void traverseFields_keyNotString_throwsClassCastException() {
        // GIVEN
        Mockito.when(mockJsonObject.isFinished()).thenReturn(false);
        Object target = new Object();
        Mockito.when(mockJsonObject.getTarget()).thenReturn(target);
        // Map with a non‑String key (Integer) – cast to String will fail.
        Map<Object, Object> jsonMap = buildJsonMap(1, "value");
        Mockito.when(mockJsonObject.entrySet()).thenReturn(jsonMap.entrySet());
        // Injector map empty – we want the cast to happen before injector lookup.
        Mockito.doReturn(mockReadOptions).when(resolverSpy).getReadOptions();
        Mockito.when(mockReadOptions.getDeepInjectorMap(target.getClass())).thenReturn(Collections.emptyMap());

        // WHEN / THEN
        Assertions.assertThrows(ClassCastException.class,
                () -> resolverSpy.traverseFields(mockJsonObject),
                "Entry key is not a String; casting should trigger ClassCastException");
    }

    @Test
    void traverseFields_readOptionsIsNull_throwsNullPointerException() {
        // GIVEN
        Mockito.when(mockJsonObject.isFinished()).thenReturn(false);
        Object target = new Object();
        Mockito.when(mockJsonObject.getTarget()).thenReturn(target);
        Mockito.when(mockJsonObject.entrySet()).thenReturn(Collections.emptyMap().entrySet());
        // Stub getReadOptions() to return null.
        Mockito.doReturn(null).when(resolverSpy).getReadOptions();

        // WHEN / THEN
        Assertions.assertThrows(NullPointerException.class,
                () -> resolverSpy.traverseFields(mockJsonObject),
                "ObjectResolver.getReadOptions() returns null; subsequent call should NPE");
    }

    @Test
    void traverseFields_injectorMapIsNull_throwsNullPointerException() {
        // GIVEN
        Mockito.when(mockJsonObject.isFinished()).thenReturn(false);
        Object target = new Object();
        Mockito.when(mockJsonObject.getTarget()).thenReturn(target);
        // Single entry – we need to get past the key cast.
        Map<Object, Object> jsonMap = buildJsonMap("someField", "someValue");
        Mockito.when(mockJsonObject.entrySet()).thenReturn(jsonMap.entrySet());
        // getDeepInjectorMap returns null.
        Mockito.doReturn(mockReadOptions).when(resolverSpy).getReadOptions();
        Mockito.when(mockReadOptions.getDeepInjectorMap(target.getClass())).thenReturn(null);

        // WHEN / THEN
        Assertions.assertThrows(NullPointerException.class,
                () -> resolverSpy.traverseFields(mockJsonObject),
                "ReadOptions.getDeepInjectorMap returns null; injectorMap.get(key) should NPE");
    }
}