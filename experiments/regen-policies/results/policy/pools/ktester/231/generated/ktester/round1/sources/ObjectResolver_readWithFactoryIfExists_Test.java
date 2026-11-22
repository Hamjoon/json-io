package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Type;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Date;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- correct Converter
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.io.JsonReader.ClassFactory;
import com.cedarsoftware.io.JsonReader.JsonClassReader;

@ExtendWith(MockitoExtension.class)
class ObjectResolver_readWithFactoryIfExists_Test {

    // -------------------------------------------------------------------------
    @Mock
    ReadOptions readOptions;

    @Mock
    ReferenceTracker referenceTracker;

    @Mock
    Converter converter;

    // The concrete resolver used in the tests
    TestObjectResolver resolver;

    /**
     * Concrete subclass exposing the protected method as public for testing.
     */
    static class TestObjectResolver extends ObjectResolver {

        TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        /**
         * Public wrapper that forwards to the protected {@code readWithFactoryIfExists}.
         */
        Object readWithFactoryIfExistsPublic(Object o, Type inferred) {
            return super.readWithFactoryIfExists(o, inferred);
        }
    }

    /**
     * Simple bean used for factory / reader tests.
     */
    static class MyBean {
        // No state required for the tests.
    }

    /**
     * Dummy classes for inheritance‑related tests.
     */
    static class BaseClass {
    }

    static class SubClass extends BaseClass {
    }

    static class SomeClass {
    }

    /**
     * Subclass that deliberately returns {@code null} for {@code getReadOptions()}
     * to simulate a mis‑configured resolver.
     */
    static class NullReadOptionsResolver extends ObjectResolver {

        NullReadOptionsResolver(ReferenceTracker rt, Converter cv) {
            // Pass a dummy (non‑null) ReadOptions to the super‑constructor; it will be ignored.
            super(mock(ReadOptions.class), rt, cv);
        }

        @Override
        public ReadOptions getReadOptions() {
            // must stay public
            // force NPE inside the method under test
            return null;
        }

        /**
         * Public wrapper for the protected method.
         */
        Object readWithFactoryIfExistsPublic(Object o, Type inferred) {
            return super.readWithFactoryIfExists(o, inferred);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for each test.
        resolver = new TestObjectResolver(readOptions, referenceTracker, converter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test interference.
        clearInvocations(readOptions, referenceTracker, converter);
    }

    /**
     * When the supplied object is not a {@code JsonObject} and the inferred type
     * cannot be resolved, the method must return {@code null}.
     */
    @Test
    void earlyExitWhenNoRawInferredAndNotJsonObject() {
        // Arrange: a plain String and a null inferred type.
        Object input = "plain string";
        // rawInferred will be null
        Type inferred = null;
        // Act
        Object result = resolver.readWithFactoryIfExistsPublic(input, inferred);
        // Assert
        assertNull(result, "Expected null because there is no raw type and the input is not a JsonObject");
    }

    /**
     * When {@link ReadOptions#isNotCustomReaderClass(Class)} reports that the
     * target class is not a custom‑reader class, the method must return {@code null}
     * without further processing.
     */
    @Test
    void earlyExitWhenReadOptionsDisallowsCustomReader() {
        // Arrange
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isReference()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(null);
        when(jsonObj.getRawType()).thenReturn((Class) String.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.hasValue()).thenReturn(false);
        // The inferred type is String.class
        Type inferred = String.class;
        // ReadOptions says the class is not a custom‑reader class.
        when(readOptions.isNotCustomReaderClass(String.class)).thenReturn(true);
        // Act
        Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
        // Assert
        assertNull(result, "Expected null because ReadOptions disallows custom readers for String");
        verify(readOptions).isNotCustomReaderClass(String.class);
        verifyNoMoreInteractions(readOptions);
    }

    /**
     * Simple type conversion path:
     * <ul>
     *   <li>the JsonObject carries a raw value</li>
     *   <li>the {@link Converter} reports that it can convert the value</li>
     *   <li>the converted value is stored via {@code JsonObject#setFinishedTarget}</li>
     * </ul>
     */
    @Test
    void simpleTypeConversionIsPerformed() {
        // Arrange
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isReference()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(null);
        when(jsonObj.getRawType()).thenReturn((Class) Integer.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.hasValue()).thenReturn(true);
        // raw value as String
        when(jsonObj.getValue()).thenReturn("123");
        // The inferred type is Integer.class
        Type inferred = Integer.class;
        // ReadOptions allows custom readers for Integer
        when(readOptions.isNotCustomReaderClass(Integer.class)).thenReturn(false);
        // Converter can convert String -> Integer
        when(converter.isSimpleTypeConversionSupported(String.class, Integer.class)).thenReturn(true);
        when(converter.convert("123", Integer.class)).thenReturn(123);
        // JsonObject#setFinishedTarget should return the converted object (the contract of the real method)
        when(jsonObj.setFinishedTarget(123, true)).thenReturn(123);
        // Act
        Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
        // Assert
        assertEquals(123, result, "Expected the converted Integer value to be returned");
        verify(converter).isSimpleTypeConversionSupported(String.class, Integer.class);
        verify(converter).convert("123", Integer.class);
        verify(jsonObj).setFinishedTarget(123, true);
    }

    /**
     * Custom class‑factory path:
     * <ul>
     *   <li>ReadOptions provides a {@code ClassFactory}</li>
     *   <li>The factory creates an instance</li>
     *   <li>If the JsonObject is marked as finished, that instance is returned</li>
     * </ul>
     */
//     @Test
//     void customClassFactoryCreatesInstance() {
//         // Arrange
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getRawType()).thenReturn((Class) MyBean.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(false);
//         // Inferred type = MyBean.class
//         Type inferred = MyBean.class;
//         // ReadOptions allows custom readers for MyBean
//         when(readOptions.isNotCustomReaderClass(MyBean.class)).thenReturn(false);
//         // Provide a mock ClassFactory
//         ClassFactory factory = mock(ClassFactory.class);
//         when(readOptions.getClassFactory(MyBean.class)).thenReturn(factory);
//         // Factory creates a new MyBean instance
//         MyBean created = new MyBean();
//         when(factory.createInstance(jsonObj, resolver)).thenReturn(created);
//         // Simulate that the JsonObject is marked as finished after factory creation
//         when(jsonObj.isFinished()).thenReturn(true);
//         // Act
//         Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
//         // Assert
//         assertSame(created, result, "Expected the instance created by the ClassFactory to be returned");
//         verify(readOptions).getClassFactory(MyBean.class);
//         verify(factory).createInstance(jsonObj, resolver);
//     }

    /**
     * Custom reader path:
     * <ul>
     *   <li>No class‑factory is supplied</li>
     *   <li>ReadOptions supplies a {@code JsonClassReader}</li>
     *   <li>The reader returns a non‑null object which is stored via {@code setFinishedTarget}</li>
     * </ul>
     */
    @Test
    void customReaderIsInvokedWhenFactoryIsAbsent() {
        // Arrange
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isReference()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(null);
        when(jsonObj.getRawType()).thenReturn((Class) MyBean.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.hasValue()).thenReturn(false);
        Type inferred = MyBean.class;
        // ReadOptions allows custom readers for MyBean
        when(readOptions.isNotCustomReaderClass(MyBean.class)).thenReturn(false);
        // No factory
        when(readOptions.getClassFactory(MyBean.class)).thenReturn(null);
        // Provide a mock JsonClassReader
        JsonClassReader reader = mock(JsonClassReader.class);
        when(readOptions.getCustomReader(MyBean.class)).thenReturn(reader);
        // Reader returns a custom object
        MyBean readResult = new MyBean();
        when(reader.read(jsonObj, resolver)).thenReturn(readResult);
        // setFinishedTarget returns the object passed to it
        when(jsonObj.setFinishedTarget(readResult, true)).thenReturn(readResult);
        // Act
        Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
        // Assert
        assertSame(readResult, result, "Expected the object returned by the custom JsonClassReader");
        verify(reader).read(jsonObj, resolver);
        verify(jsonObj).setFinishedTarget(readResult, true);
    }

    /**
     * 1. Null input validation **
     */
    @Test
    void nullInputThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> resolver.readWithFactoryIfExistsPublic(null, null), "Method must reject a null `o` argument before any processing.");
    }

    /**
     * 2. JsonObject reference handling **
     */
    @Test
    void jsonObjectReferenceReturnsNull() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isReference()).thenReturn(true);
        // other methods are irrelevant because the early return happens first
        Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, null);
        assertNull(result, "Factory should not be applied to JsonObject references.");
    }

    /**
     * 3. JsonObject with null target and missing type information **
     */
    @Test
    void jsonObjectNullTargetAndNullRawTypeReturnsNull() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isReference()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(null);
        // no type info
        when(jsonObj.getRawType()).thenReturn(null);
        Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, null);
        assertNull(result, "When both target and raw type are null, method must return null.");
    }

    @Test
    void jsonObjectNullTargetButRawTypePresentButRawInferredNullReturnsNull() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isReference()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(null);
        when(jsonObj.getRawType()).thenReturn((Class) SomeClass.class);
        // inferred type is null => rawInferred null
        Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, null);
        assertNull(result, "When rawInferred is null while targetClass is available, early‑exit returns null.");
    }

    /**
     * 4. Factory creates instance and JsonObject already finished **
     */
    @Test
    void factoryCreatesInstanceAndJsonObjectFinishedReturnsFactoryObject() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isReference()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(null);
        when(jsonObj.getRawType()).thenReturn((Class) SomeClass.class);
        when(jsonObj.isFinished()).thenReturn(true);
        when(jsonObj.hasValue()).thenReturn(false);
        Type inferred = SomeClass.class;
        when(readOptions.isNotCustomReaderClass(SomeClass.class)).thenReturn(false);
        // Spy the resolver to stub the protected createInstance method
        TestObjectResolver spyResolver = Mockito.spy(resolver);
        SomeClass created = new SomeClass();
        doReturn(created).when(spyResolver).createInstance(jsonObj);
        Object result = spyResolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
        assertSame(created, result, "Factory‑created instance should be returned when JsonObject is already finished.");
        verify(spyResolver).createInstance(jsonObj);
    }

    /**
     * 5. Factory creates instance but JsonObject not finished – continue **
     */
    @Test
    void factoryCreatesInstanceButJsonObjectNotFinishedContinuesProcessing() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isReference()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(null);
        when(jsonObj.getRawType()).thenReturn((Class) SomeClass.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.hasValue()).thenReturn(false);
        Type inferred = SomeClass.class;
        when(readOptions.isNotCustomReaderClass(SomeClass.class)).thenReturn(false);
        when(readOptions.getClassFactory(SomeClass.class)).thenReturn(null);
        when(readOptions.getCustomReader(SomeClass.class)).thenReturn(null);
        TestObjectResolver spyResolver = Mockito.spy(resolver);
        SomeClass created = new SomeClass();
        doReturn(created).when(spyResolver).createInstance(jsonObj);
        Object result = spyResolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
        assertNull(result, "Processing should continue after factory creation when JsonObject not finished, eventually returning null.");
        verify(spyResolver).createInstance(jsonObj);
    }

    /**
     * 6. Non‑JsonObject input with inferred type Object **
     */
    @Test
    void nonJsonObjectInferredObjectTypeUsesRuntimeClassAndMayEarlyExit() {
        Date date = new Date();
        // rawInferred == Object.class
        Type inferred = Object.class;
        // Simulate that Date is not a custom‑reader class
        when(readOptions.isNotCustomReaderClass(Date.class)).thenReturn(true);
        Object result = resolver.readWithFactoryIfExistsPublic(date, inferred);
        assertNull(result, "When inferred type is Object and Date is not a custom‑reader class, method should return null.");
        verify(readOptions).isNotCustomReaderClass(Date.class);
    }

    /**
     * 7. Target class differs from raw inferred and is not custom‑reader **
     */
    @Test
    void targetClassDiffersFromRawInferredAndIsNotCustomReader() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isReference()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(null);
        when(jsonObj.getRawType()).thenReturn((Class) SubClass.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.hasValue()).thenReturn(false);
        // rawInferred = BaseClass.class
        Type inferred = BaseClass.class;
        when(readOptions.isNotCustomReaderClass(SubClass.class)).thenReturn(true);
        Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
        assertNull(result, "When targetClass != rawInferred and targetClass is not a custom‑reader, method must exit early.");
        verify(readOptions).isNotCustomReaderClass(SubClass.class);
    }

    /**
     * 8. Simple type conversion not supported – falls through **
     */
    @Test
    void simpleConversionNotSupportedFallsThroughToReader() {
        JsonObject jsonObj = mock(JsonObject.class);
        Object rawValue = new Object();
        when(jsonObj.isReference()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(null);
        when(jsonObj.getRawType()).thenReturn((Class) String.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.hasValue()).thenReturn(true);
        when(jsonObj.getValue()).thenReturn(rawValue);
        Type inferred = String.class;
        when(readOptions.isNotCustomReaderClass(String.class)).thenReturn(false);
        when(converter.isSimpleTypeConversionSupported(rawValue.getClass(), String.class)).thenReturn(false);
        // No factory, no custom reader
        when(readOptions.getClassFactory(String.class)).thenReturn(null);
        when(readOptions.getCustomReader(String.class)).thenReturn(null);
        Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
        assertNull(result, "When simple conversion is not supported and no factory/reader exists, result must be null.");
        verify(converter).isSimpleTypeConversionSupported(rawValue.getClass(), String.class);
    }

    /**
     * 9. Custom class factory present but JsonObject already has target **
     */
    @Test
    void classFactorySkippedWhenJsonObjectAlreadyHasTarget() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isReference()).thenReturn(false);
        // non‑null target
        when(jsonObj.getTarget()).thenReturn(new Object());
        when(jsonObj.getRawType()).thenReturn((Class) MyBean.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.hasValue()).thenReturn(false);
        Type inferred = MyBean.class;
        when(readOptions.isNotCustomReaderClass(MyBean.class)).thenReturn(false);
        ClassFactory factory = mock(ClassFactory.class);
        when(readOptions.getClassFactory(MyBean.class)).thenReturn(factory);
        // No custom reader
        when(readOptions.getCustomReader(MyBean.class)).thenReturn(null);
        Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
        assertNull(result, "Factory should be skipped when JsonObject already has a target, leading to null result.");
        verify(readOptions).getClassFactory(MyBean.class);
        verifyNoMoreInteractions(factory);
    }

    /**
     * 10. No custom reader available **
     */
    @Test
    void noCustomReaderReturnsNull() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isReference()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(null);
        when(jsonObj.getRawType()).thenReturn((Class) MyBean.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.hasValue()).thenReturn(false);
        Type inferred = MyBean.class;
        when(readOptions.isNotCustomReaderClass(MyBean.class)).thenReturn(false);
        when(readOptions.getClassFactory(MyBean.class)).thenReturn(null);
        when(readOptions.getCustomReader(MyBean.class)).thenReturn(null);
        Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
        assertNull(result, "When no custom reader is supplied, method must return null.");
    }

    /**
     * 11. Custom reader returns null **
     */
    @Test
    void customReaderReturnsNullLeadsToNullResult() {
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isReference()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(null);
        when(jsonObj.getRawType()).thenReturn((Class) MyBean.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.hasValue()).thenReturn(false);
        Type inferred = MyBean.class;
        when(readOptions.isNotCustomReaderClass(MyBean.class)).thenReturn(false);
        when(readOptions.getClassFactory(MyBean.class)).thenReturn(null);
        JsonClassReader reader = mock(JsonClassReader.class);
        when(readOptions.getCustomReader(MyBean.class)).thenReturn(reader);
        when(reader.read(jsonObj, resolver)).thenReturn(null);
        Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
        assertNull(result, "If custom reader returns null, the method should propagate null.");
        verify(reader).read(jsonObj, resolver);
    }

    /**
     * 12. JsonObject with existing target and custom reader returns value **
     */
    @Test
    void existingTargetAndCustomReaderReturnsWrappedResult() {
        JsonObject jsonObj = mock(JsonObject.class);
        Object existingTarget = new Object();
        when(jsonObj.isReference()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(existingTarget);
        when(jsonObj.getRawType()).thenReturn((Class) MyBean.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.hasValue()).thenReturn(false);
        Type inferred = MyBean.class;
        when(readOptions.isNotCustomReaderClass(MyBean.class)).thenReturn(false);
        when(readOptions.getClassFactory(MyBean.class)).thenReturn(null);
        JsonClassReader reader = mock(JsonClassReader.class);
        when(readOptions.getCustomReader(MyBean.class)).thenReturn(reader);
        MyBean readerResult = new MyBean();
        when(reader.read(jsonObj, resolver)).thenReturn(readerResult);
        when(jsonObj.setFinishedTarget(readerResult, true)).thenReturn(readerResult);
        Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
        assertSame(readerResult, result, "Result from custom reader should be wrapped via setFinishedTarget.");
        verify(reader).read(jsonObj, resolver);
        verify(jsonObj).setFinishedTarget(readerResult, true);
    }

    /**
     * 13. Null readOptions handling – expect NPE **
     */
    @Test
    void nullReadOptionsCausesNullPointerException() {
        // Subclass that returns null for getReadOptions()
        NullReadOptionsResolver nullResolver = new NullReadOptionsResolver(referenceTracker, converter);
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isReference()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(null);
        when(jsonObj.getRawType()).thenReturn((Class) MyBean.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.hasValue()).thenReturn(false);
        Type inferred = MyBean.class;
        assertThrows(NullPointerException.class, () -> nullResolver.readWithFactoryIfExistsPublic(jsonObj, inferred), "Calling method with null ReadOptions should throw NPE.");
    }
}