package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.*;
import java.util.*;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class ObjectResolver_readWithFactoryIfExists_Test {

    // -----------------------------------------------------------------------
    @Mock
    ReadOptions mockReadOptions;

    @Mock
    ReferenceTracker mockReferenceTracker;

    @Mock
    Converter mockConverter;

    // The resolver under test
    TestableObjectResolver resolver;

    TestableObjectResolver spyResolver;

    // -----------------------------------------------------------------------
    static class TestableObjectResolver extends ObjectResolver {

        TestableObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        /**
         * expose the protected method for testing
         */
        public Object callReadWithFactoryIfExists(Object o, Type t) {
            return readWithFactoryIfExists(o, t);
        }
    }

    // -----------------------------------------------------------------------
    static class MyBean {
    }

    static class CustomBean {
    }

    static class Special {
    }

    static class Base {
    }

    static class HasReader {
    }

    static class ReaderReturnsNull {
    }

    static class NoReader {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Mockito will inject the @Mock fields; create the resolver instance
        resolver = new TestableObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter);
        // spy will delegate to real methods unless stubbed
        spyResolver = spy(resolver);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(mockReadOptions, mockReferenceTracker, mockConverter);
        // reset spy to avoid leaking stubbings
        clearInvocations(spyResolver);
    }

    // -----------------------------------------------------------------------
    private JsonObject mockJsonObject(boolean reference, Object target, Class<?> rawType, boolean hasValue, Object value, boolean finished) {
        JsonObject json = mock(JsonObject.class);
        when(json.isReference()).thenReturn(reference);
        when(json.getTarget()).thenReturn(target);
        // cast to raw Class to satisfy generic stubbing
        when(json.getRawType()).thenReturn((Class) rawType);
        when(json.hasValue()).thenReturn(hasValue);
        when(json.getValue()).thenReturn(value);
        when(json.isFinished()).thenReturn(finished);
        // setFinishedTarget: simply return the argument for verification
        when(json.setFinishedTarget(any(), eq(true))).thenAnswer(inv -> inv.getArgument(0));
        return json;
    }

    @Test
    void readWithFactoryIfExists_nullObject_throwsException() {
        // The method validates the argument via Convention.throwIfNull(...)
        // Expect IllegalArgumentException (the exact type used by Convention)
        assertThrows(IllegalArgumentException.class, () -> resolver.callReadWithFactoryIfExists(null, null));
    }

    @Test
    void readWithFactoryIfExists_nonJsonObjectAndNoInferredType_returnsNull() {
        // inferredType == null → rawInferred == null, o not a JsonObject → early exit
        Object result = resolver.callReadWithFactoryIfExists("plainString", null);
        assertNull(result);
    }

    @Test
    void readWithFactoryIfExists_inferredTypeNotCustomReader_returnsNull() {
        // Simulate an inferred type whose raw class is String
        Type inferred = String.class;
        // Configure readOptions to indicate that String is NOT a custom‑reader class
        when(mockReadOptions.isNotCustomReaderClass(String.class)).thenReturn(true);
        Object result = resolver.callReadWithFactoryIfExists("any", inferred);
        assertNull(result);
        verify(mockReadOptions).isNotCustomReaderClass(String.class);
    }

    @Test
    void readWithFactoryIfExists_jsonObjectReference_returnsNull() {
        // Mock a JsonObject that reports it is a reference
        JsonObject mockJson = mock(JsonObject.class);
        when(mockJson.isReference()).thenReturn(true);
        // The resolver will treat the supplied object as a JsonObject instance
        Object result = resolver.callReadWithFactoryIfExists(mockJson, Object.class);
        assertNull(result);
        verify(mockJson).isReference();
    }

    @Test
    void readWithFactoryIfExists_simpleConversion_isReturned() {
        // Arrange a JsonObject that contains a simple value that can be converted
        JsonObject mockJson = mock(JsonObject.class);
        when(mockJson.isReference()).thenReturn(false);
        when(mockJson.getTarget()).thenReturn(null);
        when(mockJson.getRawType()).thenReturn((Class) Integer.class);
        when(mockJson.hasValue()).thenReturn(true);
        // a String value
        when(mockJson.getValue()).thenReturn("123");
        // The inferred type is Integer.class
        Type inferred = Integer.class;
        // Converter reports simple conversion support and performs conversion
        when(mockConverter.isSimpleTypeConversionSupported(String.class, Integer.class)).thenReturn(true);
        when(mockConverter.convert("123", Integer.class)).thenReturn(123);
        // setFinishedTarget should return the JsonObject itself (or any sentinel)
        when(mockJson.setFinishedTarget(123, true)).thenReturn(mockJson);
        // Act
        Object result = resolver.callReadWithFactoryIfExists(mockJson, inferred);
        // Assert
        assertSame(mockJson, result);
        verify(mockJson).hasValue();
        verify(mockJson).getValue();
        verify(mockConverter).isSimpleTypeConversionSupported(String.class, Integer.class);
        verify(mockConverter).convert("123", Integer.class);
        verify(mockJson).setFinishedTarget(123, true);
    }

    @Test
    void factoryCreatesFinishedInstance_returnsFactoryObject() {
        // JsonObject with no target, raw type MyBean, finished flag true
        JsonObject json = mockJsonObject(false, null, MyBean.class, false, null, true);
        // Stub createInstance to return a bean instance
        MyBean created = new MyBean();
        doReturn(created).when(spyResolver).createInstance(json);
        // No need for further processing – method should return the created bean
        Object result = spyResolver.callReadWithFactoryIfExists(json, MyBean.class);
        assertSame(created, result, "Factory‑created finished instance should be returned directly");
        verify(spyResolver).createInstance(json);
        verifyNoMoreInteractions(mockReadOptions, mockConverter);
    }

    @Test
    void factoryCreatesUnfinishedInstance_thenSimpleConversionSucceeds() {
        JsonObject json = mockJsonObject(false, null, MyBean.class, true, "123", false);
        // Factory returns a non‑null object but not finished
        MyBean intermediate = new MyBean();
        doReturn(intermediate).when(spyResolver).createInstance(json);
        // Simple conversion path: value "123" -> Integer
        when(mockReadOptions.isNotCustomReaderClass(MyBean.class)).thenReturn(false);
        when(mockConverter.isSimpleTypeConversionSupported(String.class, MyBean.class)).thenReturn(true);
        when(mockConverter.convert("123", MyBean.class)).thenReturn(new MyBean());
        // setFinishedTarget should return the converted object
        when(json.setFinishedTarget(any(), eq(true))).thenAnswer(i -> i.getArgument(0));
        Object result = spyResolver.callReadWithFactoryIfExists(json, MyBean.class);
        // The result should be the object returned by setFinishedTarget (the converted bean)
        assertNotNull(result);
        assertTrue(result instanceof MyBean);
        verify(mockConverter).isSimpleTypeConversionSupported(String.class, MyBean.class);
    }

    @Test
    void targetClassDiffersAndIsExcluded_returnsNull() {
        JsonObject json = mockJsonObject(false, new Object(), Special.class, false, null, false);
        when(mockReadOptions.isNotCustomReaderClass(Special.class)).thenReturn(true);
        // inferred type is Base.class, rawInferred = Base.class
        Object result = spyResolver.callReadWithFactoryIfExists(json, Base.class);
        assertNull(result, "When targetClass differs and is excluded, method must return null");
        verify(mockReadOptions).isNotCustomReaderClass(Special.class);
    }

    @Test
    void simpleConversionNotSupported_thenCustomFactoryCreatesFinishedInstance() {
        JsonObject json = mockJsonObject(false, null, CustomBean.class, false, null, false);
        // simple conversion not applicable
        when(mockReadOptions.isNotCustomReaderClass(CustomBean.class)).thenReturn(false);
        when(mockConverter.isSimpleTypeConversionSupported(any(), any())).thenReturn(false);
        // class factory present
        JsonReader.ClassFactory factory = mock(JsonReader.ClassFactory.class);
        when(mockReadOptions.getClassFactory(CustomBean.class)).thenReturn(factory);
        // createInstanceUsingClassFactory returns an object and marks json as finished
        CustomBean created = new CustomBean();
        doReturn(created).when(spyResolver).createInstanceUsingClassFactory(CustomBean.class, json);
        when(json.isFinished()).thenReturn(true);
        Object result = spyResolver.callReadWithFactoryIfExists(json, CustomBean.class);
        assertSame(created, result, "Factory‑created finished instance should be returned");
        // The factory's createInstance method is exercised inside the resolver; no direct verification needed
    }

    @Test
    void customFactoryUnfinished_thenCustomReaderUsed() {
        JsonObject json = mockJsonObject(false, null, CustomBean.class, false, null, false);
        when(mockReadOptions.isNotCustomReaderClass(CustomBean.class)).thenReturn(false);
        when(mockConverter.isSimpleTypeConversionSupported(any(), any())).thenReturn(false);
        // class factory returns object but json not finished
        JsonReader.ClassFactory factory = mock(JsonReader.ClassFactory.class);
        when(mockReadOptions.getClassFactory(CustomBean.class)).thenReturn(factory);
        CustomBean intermediate = new CustomBean();
        doReturn(intermediate).when(spyResolver).createInstanceUsingClassFactory(CustomBean.class, json);
        when(json.isFinished()).thenReturn(false);
        // custom reader present and returns final object
        JsonReader.JsonClassReader reader = mock(JsonReader.JsonClassReader.class);
        when(mockReadOptions.getCustomReader(CustomBean.class)).thenReturn(reader);
        Object finalObj = new CustomBean();
        when(reader.read(json, spyResolver)).thenReturn(finalObj);
        when(json.setFinishedTarget(finalObj, true)).thenReturn(finalObj);
        Object result = spyResolver.callReadWithFactoryIfExists(json, CustomBean.class);
        assertSame(finalObj, result, "When factory is unfinished, custom reader result should be returned");
        verify(reader).read(json, spyResolver);
    }

    @Test
    void customReaderReturnsNonNullObject() {
        JsonObject json = mockJsonObject(false, null, HasReader.class, false, null, false);
        when(mockReadOptions.isNotCustomReaderClass(HasReader.class)).thenReturn(false);
        when(mockReadOptions.getCustomReader(HasReader.class)).thenReturn(mock(JsonReader.JsonClassReader.class));
        JsonReader.JsonClassReader reader = mockReadOptions.getCustomReader(HasReader.class);
        Object produced = new HasReader();
        when(reader.read(json, spyResolver)).thenReturn(produced);
        when(json.setFinishedTarget(produced, true)).thenReturn(produced);
        Object result = spyResolver.callReadWithFactoryIfExists(json, HasReader.class);
        assertSame(produced, result);
        verify(reader).read(json, spyResolver);
    }

    @Test
    void customReaderReturnsNull_resultsInNull() {
        JsonObject json = mockJsonObject(false, null, ReaderReturnsNull.class, false, null, false);
        when(mockReadOptions.isNotCustomReaderClass(ReaderReturnsNull.class)).thenReturn(false);
        JsonReader.JsonClassReader reader = mock(JsonReader.JsonClassReader.class);
        when(mockReadOptions.getCustomReader(ReaderReturnsNull.class)).thenReturn(reader);
        when(reader.read(json, spyResolver)).thenReturn(null);
        Object result = spyResolver.callReadWithFactoryIfExists(json, ReaderReturnsNull.class);
        assertNull(result, "Null from custom reader should propagate as null");
    }

    @Test
    void nonJsonObjectWithInferredObjectClass_usesObjectClassAsTarget() {
        Double value = 3.14;
        // inferred type is Object.class → targetClass becomes value.getClass()
        when(mockReadOptions.isNotCustomReaderClass(Double.class)).thenReturn(false);
        // no reader
        when(mockReadOptions.getCustomReader(Double.class)).thenReturn(null);
        Object result = spyResolver.callReadWithFactoryIfExists(value, Object.class);
        assertNull(result, "No custom reader and no conversion → null");
        verify(mockReadOptions).isNotCustomReaderClass(Double.class);
    }

    @Test
    void parameterizedInferredTypeFallsBackToRawClassAndReturnsNull() {
        // Simulate a ParameterizedType for List<Integer>
        ParameterizedType paramType = mock(ParameterizedType.class);
        when(paramType.getRawType()).thenReturn(List.class);
        when(mockReadOptions.isNotCustomReaderClass(List.class)).thenReturn(false);
        when(mockReadOptions.getCustomReader(List.class)).thenReturn(null);
        Object result = spyResolver.callReadWithFactoryIfExists(new ArrayList<>(Arrays.asList(1, 2, 3)), paramType);
        assertNull(result, "No custom reader/factory for List → null");
        verify(mockReadOptions).isNotCustomReaderClass(List.class);
    }

    @Test
    void nonJsonObjectWithInferredIntegerAndSimpleConversionSucceeds() {
        // Plain String "456" with inferred Integer.class
        String raw = "456";
        when(mockReadOptions.isNotCustomReaderClass(Integer.class)).thenReturn(false);
        when(mockConverter.isSimpleTypeConversionSupported(String.class, Integer.class)).thenReturn(true);
        when(mockConverter.convert("456", Integer.class)).thenReturn(456);
        Object result = spyResolver.callReadWithFactoryIfExists(raw, Integer.class);
        assertEquals(456, result);
        verify(mockConverter).convert("456", Integer.class);
    }

    @Test
    void jsonObjectWithNullRawTypeAndNonNullTarget_throwsNPE() {
        JsonObject json = mockJsonObject(false, new Object(), null, false, null, false);
        // inferred type is String.class → rawInferred = String.class
        when(mockReadOptions.isNotCustomReaderClass(String.class)).thenReturn(false);
        // The method will attempt readOptions.isNotCustomReaderClass(targetClass) where targetClass is null
        assertThrows(NullPointerException.class, () -> spyResolver.callReadWithFactoryIfExists(json, String.class));
    }

    @Test
    void jsonObjectHasValueNull_causesNPE_inSimpleConversionCheck() {
        JsonObject json = mockJsonObject(false, null, String.class, true, null, false);
        when(mockReadOptions.isNotCustomReaderClass(String.class)).thenReturn(false);
        // The converter will be called, but value is null → NPE when value.getClass()
        assertThrows(NullPointerException.class, () -> spyResolver.callReadWithFactoryIfExists(json, String.class));
    }

    @Test
    void missingReadOptions_causesNPE_onEarlyCustomReaderCheck() {
        // Build a resolver whose getReadOptions returns null
        TestableObjectResolver resolverWithNoReadOptions = new TestableObjectResolver(null, mockReferenceTracker, mockConverter) {

            @Override
            public ReadOptions getReadOptions() {
                return null;
            }
        };
        // Use spy to keep other behaviours intact
        TestableObjectResolver spy = spy(resolverWithNoReadOptions);
        // Non‑JsonObject path with inferred Integer.class
        Integer value = 10;
        assertThrows(NullPointerException.class, () -> spy.callReadWithFactoryIfExists(value, Integer.class));
    }

    @Test
    void missingConverter_causesNPE_duringSimpleConversionCheck() {
        // Resolver with null converter
        TestableObjectResolver resolverNoConverter = new TestableObjectResolver(mockReadOptions, mockReferenceTracker, null) {

            @Override
            public Converter getConverter() {
                return null;
            }
        };
        TestableObjectResolver spy = spy(resolverNoConverter);
        // JsonObject with a value that would trigger simple conversion
        JsonObject json = mockJsonObject(false, null, Integer.class, true, "123", false);
        when(mockReadOptions.isNotCustomReaderClass(Integer.class)).thenReturn(false);
        assertThrows(NullPointerException.class, () -> spy.callReadWithFactoryIfExists(json, Integer.class));
    }
}
