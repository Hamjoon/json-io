package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class Resolver_createInstance_Test {

    /**
     * Shared test fixtures
     */
    private static ReadOptions readOptions;

    private static ReferenceTracker references;

    /**
     * Per‑test fixtures
     */
    @Mock
    private Converter // mocked because conversion logic is external
    converter;

    // concrete test subclass
    private Resolver resolver;

    /**
     * Dummy class that a custom factory could create.
     */
    private static class MyCustom {
    }

    /**
     * Class with no zero‑arg constructor – used to provoke an exception from
     *  {@code createInstanceUsingType}.
     */
    private static class NoDefaultConstructor {

        private NoDefaultConstructor(String ignored) {
        }
    }

    /**
     * Class whose factory deliberately throws a runtime exception.
     */
    private static class ProblematicClass {
    }

    @BeforeAll
    static void setupBeforeAll() {
        // ReadOptions and ReferenceTracker are abstract in this version of the library.
        // For the purposes of these tests we only need them as placeholders,
        // so we create simple Mockito mocks.
        readOptions = mock(ReadOptions.class);
        references = mock(ReferenceTracker.class);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete implementation of the abstract Resolver.
        resolver = new Resolver(readOptions, references, converter) {

            @Override
            public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
                // no‑op for tests
            }

            @Override
            protected void cleanup() {
                // no‑op for tests
            }

            @Override
            protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
                // not needed for the scenarios we test
                return null;
            }

            @Override
            public void traverseFields(JsonObject jsonObj) {
                // no‑op for tests
            }

            @Override
            public <T> T toJavaObjects(JsonObject rootObj, Class<T> root) {
                // not used in these unit tests
                return null;
            }

            @Override
            protected void traverseArray(JsonObject jsonObj) {
                // no‑op for tests
            }

            @Override
            protected void traverseCollection(JsonObject jsonObj) {
                // no‑op for tests
            }

            @Override
            protected void traverseMap(JsonObject jsonObj) {
                // no‑op for tests
            }

            @Override
            public void traverseSpecificType(JsonObject jsonObj) {
                // no‑op for tests
            }

            @Override
            public boolean valueToTarget(JsonObject jsonObject) {
                // not needed for the current tests
                return false;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(converter);
    }

    /**
     * Retrieves the private static final {@code NO_FACTORY} marker from {@link Resolver}
     * using reflection.  This is needed because the constant is declared {@code private}.
     */
    private static String getNoFactoryMarker() {
        try {
            Field f = Resolver.class.getDeclaredField("NO_FACTORY");
            f.setAccessible(true);
            return (String) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void createInstance_ReturnsExistingTarget_WhenTargetAlreadySet() {
        // GIVEN
        JsonObject json = new JsonObject();
        String existing = "alreadyCreated";
        // target is pre‑populated
        json.setTarget(existing);
        // WHEN
        Object result = resolver.createInstance(json);
        // THEN
        assertSame(existing, result, "Resolver should return the pre‑existing target object");
    }

    @Test
    void createInstance_UsesConverter_WhenConversionSupportedForValue() {
        // GIVEN
        JsonObject json = new JsonObject();
        // we want a String instance
        json.setJavaType(String.class);
        // raw JSON value is an Integer
        json.setValue(123);
        // no target yet
        json.setTarget(null);
        // Mock converter behaviour
        when(converter.isConversionSupportedFor(Integer.class, String.class)).thenReturn(true);
        when(converter.convert(123, String.class)).thenReturn("123");
        // WHEN
        Object result = resolver.createInstance(json);
        // THEN
        assertEquals("123", result);
        // The JsonObject should now be marked as finished and hold the converted value.
        assertTrue(json.isFinished, "JsonObject should be marked as finished after conversion");
        assertEquals("123", json.getTarget(), "JsonObject target should be the converted value");
    }

    @Test
    void createInstance_ConvertsMapWhenValueIsJsonObjectAndMapConversionSupported() {
        // GIVEN
        JsonObject json = new JsonObject();
        // arbitrary target type that can be built from a Map
        json.setJavaType(java.util.Date.class);
        // value is null – we are dealing with a JsonObject map
        json.setValue(null);
        json.setTarget(null);
        // Simulate a non‑empty JsonObject (contains at least one key)
        json.put("someKey", "someValue");
        // Mock converter to claim it can convert a Map to the target type
        when(converter.isConversionSupportedFor(java.util.Map.class, java.util.Date.class)).thenReturn(true);
        java.util.Date fakeDate = new java.util.Date();
        when(converter.convert(json, java.util.Date.class)).thenReturn(fakeDate);
        // WHEN
        Object result = resolver.createInstance(json);
        // THEN
        assertSame(fakeDate, result);
        assertTrue(json.isFinished, "JsonObject should be marked as finished after map conversion");
    }

    @Test
    void createInstance_CreatesArrayWhenTargetTypeIsArrayOrObjectAndJsonArrayPresent() {
        // GIVEN
        JsonObject json = new JsonObject();
        // target type is an array
        json.setJavaType(Object[].class);
        json.setJsonArray(new Object[] { "a", "b", "c" });
        json.setTarget(null);
        // WHEN
        Object result = resolver.createInstance(json);
        // THEN
        assertTrue(result.getClass().isArray(), "Result should be an array");
        assertEquals(3, java.lang.reflect.Array.getLength(result));
        // The resolver only allocates the array; it does not copy the values.
        // Verify the length and type only.
    }

    @Test
    void createInstance_DelegatesToFactoryWhenFactoryReturnsNonNoFactoryMarker() {
        // GIVEN
        JsonObject json = new JsonObject();
        json.setJavaType(String.class);
        json.setTarget(null);
        // Spy on the resolver to stub the factory method
        Resolver spyResolver = Mockito.spy(resolver);
        // Simulate a custom factory that creates a String instance
        doReturn("factoryCreated").when(spyResolver).createInstanceUsingClassFactory(String.class, json);
        // WHEN
        Object result = spyResolver.createInstance(json);
        // THEN
        assertEquals("factoryCreated", result);
        // Verify that the factory method was indeed consulted.
        verify(spyResolver, times(1)).createInstanceUsingClassFactory(String.class, json);
    }

    @Test
    void createInstance_FallsBackToCreateInstanceUsingTypeWhenNoFactoryOrConversion() {
        // GIVEN
        JsonObject json = new JsonObject();
        // a type that is not handled earlier
        json.setJavaType(java.util.ArrayList.class);
        json.setTarget(null);
        // Use a spy so we can stub the factory method
        Resolver spyResolver = Mockito.spy(resolver);
        doReturn(getNoFactoryMarker()).when(spyResolver).createInstanceUsingClassFactory(java.util.ArrayList.class, json);
        // WHEN
        Object result = spyResolver.createInstance(json);
        // THEN
        assertTrue(result instanceof java.util.ArrayList, "When no factory or conversion applies, a new instance of the type should be created");
    }

    @Test
    void createInstance_MapConversionThrows_ExceptionIsSwallowedAndFactoryIsChecked() {
        // GIVEN
        JsonObject json = new JsonObject();
        json.setJavaType(java.util.Date.class);
        // make it non‑empty
        json.put("a", 1);
        // Converter claims it can convert, but throws an exception
        when(converter.isConversionSupportedFor(Map.class, java.util.Date.class)).thenReturn(true);
        when(converter.convert(json, java.util.Date.class)).thenThrow(new RuntimeException("conversion failure"));
        // Stub the factory to return the NO_FACTORY marker
        Resolver spy = Mockito.spy(resolver);
        doReturn(getNoFactoryMarker()).when(spy).createInstanceUsingClassFactory(java.util.Date.class, json);
        // WHEN
        Object result = spy.createInstance(json);
        // THEN
        // The exception from the converter is swallowed, so we fall through to the factory.
        // The factory returns NO_FACTORY, therefore the method finally calls createInstanceUsingType.
        // For java.util.Date the default path creates a new Date instance.
        assertTrue(result instanceof java.util.Date, "After swallowing the conversion exception, a Date instance should be created");
    }

    @Test
    void createInstance_ArrayHandling_ZeroLengthArray() {
        // GIVEN
        JsonObject json = new JsonObject();
        json.setJavaType(int[].class);
        // empty array representation
        json.setJsonArray(new Object[0]);
        json.setTarget(null);
        // WHEN
        Object result = resolver.createInstance(json);
        // THEN
        assertTrue(result.getClass().isArray(), "Result should be an array");
        assertEquals(0, Array.getLength(result), "Array length should be zero");
        // The resolver does not mark the JsonObject as finished for zero‑length arrays,
        // so we do not assert json.isFinished here.
    }

    @Test
    void createInstance_ObjectTypeWithKeysBlocksGenericObjectArrayAllocation() {
        // GIVEN
        JsonObject json = new JsonObject();
        json.setJavaType(Object.class);
        json.setJsonArray(new Object[] { "x", "y" });
        // presence of the special KEYS field
        json.put(JsonValue.KEYS, "someKey");
        json.setTarget(null);
        // Stub factory to return NO_FACTORY so we reach the generic‑Object[] shortcut
        Resolver spyResolver = Mockito.spy(resolver);
        doReturn(getNoFactoryMarker()).when(spyResolver).createInstanceUsingClassFactory(Object.class, json);
        // WHEN
        Object result = spyResolver.createInstance(json);
        // THEN
        // Because KEYS is present, the resolver must *not* allocate an Object[].
        // It should fall through to createInstanceUsingType, which for Object.class returns a plain Object.
        assertFalse(result.getClass().isArray(), "Result should NOT be an array when KEYS field is present");
    }

    @Test
    void createInstance_ConverterMapConversionWithoutValue_Succeeds() {
        // GIVEN
        JsonObject json = new JsonObject();
        json.setJavaType(HashMap.class);
        // make it non‑empty
        json.put("a", 1);
        // No direct value (hasValue() == false)
        // Mock converter support for Map → HashMap
        when(converter.isConversionSupportedFor(Map.class, HashMap.class)).thenReturn(true);
        HashMap<String, Integer> fakeMap = new HashMap<>();
        fakeMap.put("a", 1);
        when(converter.convert(json, HashMap.class)).thenReturn(fakeMap);
        // WHEN
        Object result = resolver.createInstance(json);
        // THEN
        assertSame(fakeMap, result);
        assertTrue(json.isFinished, "JsonObject should be marked as finished after map conversion");
    }

    @Test
    void createInstance_ConverterMapConversionWithoutValue_ThrowsExceptionIsSwallowed() {
        // GIVEN
        JsonObject json = new JsonObject();
        json.setJavaType(HashMap.class);
        // non‑empty
        json.put("a", 1);
        // Converter claims it can convert but throws
        when(converter.isConversionSupportedFor(Map.class, HashMap.class)).thenReturn(true);
        when(converter.convert(json, HashMap.class)).thenThrow(new RuntimeException("conversion failure"));
        // Stub factory to return NO_FACTORY so we continue to default path
        Resolver spyResolver = Mockito.spy(resolver);
        doReturn(getNoFactoryMarker()).when(spyResolver).createInstanceUsingClassFactory(HashMap.class, json);
        // WHEN
        Object result = spyResolver.createInstance(json);
        // THEN
        // The exception is swallowed; the default path creates a new HashMap instance.
        assertTrue(result instanceof HashMap, "After swallowing the exception, a HashMap should be created");
    }

    @Test
    void createInstance_NullConverter_NullPointerException() {
        // GIVEN
        // Create a Resolver with a null converter (bypass the @Mock injected one)
        Resolver resolverWithNullConverter = new Resolver(readOptions, references, null) {

            @Override
            public void assignField(JsonObject jsonObj, Injector injector, Object rhs) {
            }

            @Override
            protected void cleanup() {
            }

            @Override
            protected Object readWithFactoryIfExists(Object o, Class<?> compType) {
                return null;
            }

            @Override
            public void traverseFields(JsonObject jsonObj) {
            }

            @Override
            public <T> T toJavaObjects(JsonObject rootObj, Class<T> root) {
                return null;
            }

            @Override
            protected void traverseArray(JsonObject jsonObj) {
            }

            @Override
            protected void traverseCollection(JsonObject jsonObj) {
            }

            @Override
            protected void traverseMap(JsonObject jsonObj) {
            }

            @Override
            public void traverseSpecificType(JsonObject jsonObj) {
            }

            @Override
            public boolean valueToTarget(JsonObject jsonObject) {
                return false;
            }
        };
        JsonObject json = new JsonObject();
        json.setJavaType(String.class);
        json.setTarget(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> resolverWithNullConverter.createInstance(json), "Resolver should throw NPE when its Converter field is null");
    }

    @Test
    void createInstance_ConverterClaimsSupportButConversionThrows_PropagatesException() {
        // GIVEN
        JsonObject json = new JsonObject();
        json.setJavaType(Long.class);
        json.setValue("not-a-number");
        json.setTarget(null);
        when(converter.isConversionSupportedFor(String.class, Long.class)).thenReturn(true);
        when(converter.convert("not-a-number", Long.class)).thenThrow(new NumberFormatException("For input string: \"not-a-number\""));
        // WHEN / THEN
        NumberFormatException ex = assertThrows(NumberFormatException.class, () -> resolver.createInstance(json), "The NumberFormatException from the converter should propagate");
        assertEquals("For input string: \"not-a-number\"", ex.getMessage());
    }

    @Test
    void createInstance_ClassFactoryThrowsException_Propagates() {
        // GIVEN
        JsonObject json = new JsonObject();
        json.setJavaType(ProblematicClass.class);
        json.setTarget(null);
        Resolver spy = Mockito.spy(resolver);
        doThrow(new RuntimeException("factory failure")).when(spy).createInstanceUsingClassFactory(ProblematicClass.class, json);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spy.createInstance(json), "Exception thrown by the class factory should propagate");
        assertEquals("factory failure", ex.getMessage());
    }

    @Test
    void createInstance_CreateInstanceUsingTypeThrowsException_Propagates() {
        // GIVEN
        JsonObject json = new JsonObject();
        json.setJavaType(NoDefaultConstructor.class);
        json.setTarget(null);
        // Stub factory to return NO_FACTORY so we reach the final path
        Resolver spyResolver = Mockito.spy(resolver);
        doReturn(getNoFactoryMarker()).when(spyResolver).createInstanceUsingClassFactory(NoDefaultConstructor.class, json);
        // WHEN / THEN
        // The private method createInstanceUsingType will attempt to instantiate the class
        // and fail because there is no no‑arg constructor.
        Exception ex = assertThrows(Exception.class, () -> spyResolver.createInstance(json), "Instantiating a class without a default constructor should throw");
        // The exact exception type depends on the internal implementation.
    }

    @Test
    void createInstance_NullJavaType_NullPointerExceptionInArrayHandling() {
        // GIVEN
        JsonObject json = new JsonObject();
        // explicitly null
        json.setJavaType(null);
        json.setJsonArray(new Object[] { 1, 2, 3 });
        json.setTarget(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> resolver.createInstance(json), "Null javaType should cause NPE when the code checks c.isArray()");
    }
}
