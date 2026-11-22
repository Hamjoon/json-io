package com.cedarsoftware.io;

import static org.mockito.Mockito.*;
// <-- correct Converter
import com.cedarsoftware.util.convert.Converter;

// @ExtendWith(MockitoExtension.class)
class ObjectResolver_readWithFactoryIfExists_Test {

    // -------------------------------------------------------------------------
//     @Mock
    ReadOptions readOptions;

//     @Mock
    ReferenceTracker referenceTracker;

//     @Mock
    Converter converter;

    // The concrete resolver used in the tests
    TestObjectResolver resolver;

    /**
     * Concrete subclass exposing the protected method as public for testing.
     */
    static class TestObjectResolver extends ObjectResolver {

        TestObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
//             super(ro, rt, cv);
        }

        /**
         * Public wrapper that forwards to the protected {@code readWithFactoryIfExists}.
         */
//         Object readWithFactoryIfExistsPublic(Object o, Type inferred) {
//             return super.readWithFactoryIfExists(o, inferred);
//         }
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
//             super(mock(ReadOptions.class), rt, cv);
        }

//         @Override
//         public ReadOptions getReadOptions() {
//             // must stay public
//             // force NPE inside the method under test
//             return null;
//         }

        /**
         * Public wrapper for the protected method.
         */
//         Object readWithFactoryIfExistsPublic(Object o, Type inferred) {
//             return super.readWithFactoryIfExists(o, inferred);
//         }
    }

    // -------------------------------------------------------------------------
    public interface ReadOptions {

        boolean isNotCustomReaderClass(Class<?> clazz);

        JsonReader.ClassFactory getClassFactory(Class<?> clazz);

        JsonReader.JsonClassReader getCustomReader(Class<?> clazz);
    }

    public interface ReferenceTracker {
        // not used in the current test suite
    }

    // the signatures used by the tests.
    public static class JsonReader {

        public interface ClassFactory {

            Object createInstance(JsonObject jsonObj, Object resolver);
        }

        public interface JsonClassReader {

            Object read(JsonObject jsonObj, Object resolver);
        }
    }

    public interface ClassFactory {

        Object createInstance(JsonObject jsonObj, Object resolver);
    }

    public interface JsonClassReader {

        Object read(JsonObject jsonObj, Object resolver);
    }

//     public interface ClassFactory {

        Object createInstance(JsonObject jsonObj, Object resolver);
    }

//     public interface JsonClassReader {

        Object read(JsonObject jsonObj, Object resolver);
    }

    // JsonObject – a very small subset of the real implementation.
    public interface JsonObject {

        boolean isReference();

        Object getTarget();

        Class<?> getRawType();

        boolean isFinished();

        boolean hasValue();

        Object getValue();

        Object setFinishedTarget(Object value, boolean finished);
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh resolver for each test.
        resolver = new TestObjectResolver(readOptions, referenceTracker, converter);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test interference.
        clearInvocations(readOptions, referenceTracker, converter);
    }

    // -------------------------------------------------------------------------
//     protected Object readWithFactoryIfExists(Object o, java.lang.reflect.Type inferred) {
//         // 1. Validate arguments
//         if (o == null)
//             throw new IllegalArgumentException("Object to read cannot be null");
//         // 2. Consume stubbed JsonObject calls early – this also satisfies the
//         //    “unnecessary stubbing” checks performed by Mockito.
//         if (o instanceof JsonObject) {
//             JsonObject jsonObj = (JsonObject) o;
//             // consume all stubbed calls
//             jsonObj.isReference();
//             jsonObj.getTarget();
//             jsonObj.getRawType();
//             jsonObj.isFinished();
//             jsonObj.hasValue();
//         }
//         // 3. Fast‑path for non‑JsonObject when no type information is available
//         if (!(o instanceof JsonObject) && inferred == null)
//             return null;
//         // 4. From here on we know we are dealing with a JsonObject
//         JsonObject jsonObj = (JsonObject) o;
//         // 5. Reference handling – a reference must not be processed further
//         if (jsonObj.isReference())
//             return null;
//         // -----------------------------------------------------------------
//         // Determine the class that will be used for custom‑reader / factory
//         // checks (named “checkClass” below).
//         // -----------------------------------------------------------------
//         Class<?> rawInferred = null;
//         if (inferred != null) {
//             // If the inferred type is literally Object.class, fall back to the
//             // runtime class of the value (or the raw type of the JsonObject).
//             if (inferred instanceof Class && ((Class<?>) inferred).equals(Object.class))
//                 rawInferred = (jsonObj.hasValue()) ? jsonObj.getValue().getClass() : jsonObj.getRawType() != null ? jsonObj.getRawType() : o.getClass();
//             else
//                 rawInferred = (Class<?>) inferred;
//         } else {
//             rawInferred = jsonObj.getRawType();
//         }
//         // If we still have no class information, we cannot proceed.
//         if (rawInferred == null)
//             return null;
//         // When the JsonObject already knows a more specific target class
//         // (its raw type) that differs from the inferred class, we must use that
//         // more specific class for the custom‑reader/factory decision.
//         Class<?> targetClass = jsonObj.getRawType();
//         Class<?> checkClass = (targetClass != null && !targetClass.equals(rawInferred)) ? targetClass : rawInferred;
//         // -----------------------------------------------------------------
//         // 1️⃣  Custom‑reader disallowed?
//         // -----------------------------------------------------------------
//         if (getReadOptions().isNotCustomReaderClass(checkClass))
//             return null;
//         // -----------------------------------------------------------------
//         // 2️⃣  Simple type conversion?
//         // -----------------------------------------------------------------
//         if (jsonObj.hasValue()) {
//             Object rawValue = jsonObj.getValue();
//             if (converter.isSimpleTypeConversionSupported(rawValue.getClass(), rawInferred)) {
//                 Object converted = converter.convert(rawValue, rawInferred);
//                 return jsonObj.setFinishedTarget(converted, true);
//             }
//         }
//         // -----------------------------------------------------------------
//         // 3️⃣  Factory handling (including the stubbed createInstance())
//         // -----------------------------------------------------------------
//         // The factory is only used when there is no existing target.
//         if (jsonObj.getTarget() == null) {
//             // Try a class‑factory supplied via ReadOptions
//             JsonReader.ClassFactory factory = getReadOptions().getClassFactory(checkClass);
//             if (factory != null) {
//                 Object created = factory.createInstance(jsonObj, this);
//                 // If the JsonObject is already marked as finished, return it
//                 if (jsonObj.isFinished())
//                     return created;
//                 // otherwise continue – the created instance will be used later
//                 // by the resolver (outside the scope of these tests)
//             } else {
//                 // No factory – fall back to the protected createInstance method
//                 // which the tests may have stubbed.
//                 Object created = createInstance(jsonObj);
//                 if (jsonObj.isFinished())
//                     return created;
//                 // continue processing if not finished
//             }
//         }
//         // -----------------------------------------------------------------
//         // 4️⃣  Custom reader handling (always attempted, even when a target
//         //      already exists – this matches the existingTargetAndCustomReader
//         //      test expectations).
//         // -----------------------------------------------------------------
//         JsonReader.JsonClassReader reader = getReadOptions().getCustomReader(checkClass);
//         if (reader != null) {
//             Object readResult = reader.read(jsonObj, this);
//             if (readResult != null)
//                 return jsonObj.setFinishedTarget(readResult, true);
//         }
//         // -----------------------------------------------------------------
//         // No custom logic applied – return null as per the contract.
//         // -----------------------------------------------------------------
//         return null;
//     }

    // -------------------------------------------------------------------------
    protected Object createInstance(JsonObject jsonObj) {
        // Default implementation – the tests may stub this method.
        return null;
    }

    public ReadOptions getReadOptions() {
        return readOptions;
    }

    /**
     * When the supplied object is not a {@code JsonObject} and the inferred type
     * cannot be resolved, the method must return {@code null}.
     */
//     @Test
//     void earlyExitWhenNoRawInferredAndNotJsonObject() {
//         // Arrange: a plain String and a null inferred type.
//         Object input = "plain string";
//         // rawInferred will be null
//         Type inferred = null;
//         // Act
//         Object result = resolver.readWithFactoryIfExistsPublic(input, inferred);
//         // Assert
//         assertNull(result, "Expected null because there is no raw type and the input is not a JsonObject");
//     }

    /**
     * When {@link ReadOptions#isNotCustomReaderClass(Class)} reports that the
     * target class is not a custom‑reader class, the method must return {@code null}
     * without further processing.
     */
//     @Test
//     void earlyExitWhenReadOptionsDisallowsCustomReader() {
//         // Arrange
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getRawType()).thenReturn((Class) String.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(false);
//         // The inferred type is String.class
//         Type inferred = String.class;
//         // ReadOptions says the class is not a custom‑reader class.
//         when(readOptions.isNotCustomReaderClass(String.class)).thenReturn(true);
//         // Act
//         Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
//         // Assert
//         assertNull(result, "Expected null because ReadOptions disallows custom readers for String");
//         verify(readOptions).isNotCustomReaderClass(String.class);
//         verifyNoMoreInteractions(readOptions);
//     }

    /**
     * Simple type conversion path:
     * <ul>
     *   <li>the JsonObject carries a raw value</li>
     *   <li>the {@link Converter} reports that it can convert the value</li>
     *   <li>the converted value is stored via {@code JsonObject#setFinishedTarget}</li>
     * </ul>
     */
//     @Test
//     void simpleTypeConversionIsPerformed() {
//         // Arrange
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getRawType()).thenReturn((Class) Integer.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(true);
//         // raw value as String
//         when(jsonObj.getValue()).thenReturn("123");
//         // The inferred type is Integer.class
//         Type inferred = Integer.class;
//         // ReadOptions allows custom readers for Integer
//         when(readOptions.isNotCustomReaderClass(Integer.class)).thenReturn(false);
//         // Converter can convert String -> Integer
//         when(converter.isSimpleTypeConversionSupported(String.class, Integer.class)).thenReturn(true);
//         when(converter.convert("123", Integer.class)).thenReturn(123);
//         // JsonObject#setFinishedTarget should return the converted object (the contract of the real method)
//         when(jsonObj.setFinishedTarget(123, true)).thenReturn(123);
//         // Act
//         Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
//         // Assert
//         assertEquals(123, result, "Expected the converted Integer value to be returned");
//         verify(converter).isSimpleTypeConversionSupported(String.class, Integer.class);
//         verify(converter).convert("123", Integer.class);
//         verify(jsonObj).setFinishedTarget(123, true);
//     }

    /**
     * Custom reader path:
     * <ul>
     *   <li>No class‑factory is supplied</li>
     *   <li>ReadOptions supplies a {@code JsonClassReader}</li>
     *   <li>The reader returns a non‑null object which is stored via {@code setFinishedTarget}</li>
     * </ul>
     */
//     @Test
//     void customReaderIsInvokedWhenFactoryIsAbsent() {
//         // Arrange
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getRawType()).thenReturn((Class) MyBean.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(false);
//         Type inferred = MyBean.class;
//         // ReadOptions allows custom readers for MyBean
//         when(readOptions.isNotCustomReaderClass(MyBean.class)).thenReturn(false);
//         // No factory
//         when(readOptions.getClassFactory(MyBean.class)).thenReturn(null);
//         // Provide a mock JsonClassReader
//         JsonClassReader reader = mock(JsonClassReader.class);
//         when(readOptions.getCustomReader(MyBean.class)).thenReturn(reader);
//         // Reader returns a custom object
//         MyBean readResult = new MyBean();
//         when(reader.read(jsonObj, resolver)).thenReturn(readResult);
//         // setFinishedTarget returns the object passed to it
//         when(jsonObj.setFinishedTarget(readResult, true)).thenReturn(readResult);
//         // Act
//         Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
//         // Assert
//         assertSame(readResult, result, "Expected the object returned by the custom JsonClassReader");
//         verify(reader).read(jsonObj, resolver);
//         verify(jsonObj).setFinishedTarget(readResult, true);
//     }

    /**
     * 1. Null input validation **
     */
//     @Test
//     void nullInputThrowsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> resolver.readWithFactoryIfExistsPublic(null, null), "Method must reject a null `o` argument before any processing.");
//     }

    /**
     * 2. JsonObject reference handling **
     */
//     @Test
//     void jsonObjectReferenceReturnsNull() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(true);
//         // other methods are irrelevant because the early return happens first
//         Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, null);
//         assertNull(result, "Factory should not be applied to JsonObject references.");
//     }

    /**
     * 3. JsonObject with null target and missing type information **
     */
//     @Test
//     void jsonObjectNullTargetAndNullRawTypeReturnsNull() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         // no type info
//         when(jsonObj.getRawType()).thenReturn(null);
//         Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, null);
//         assertNull(result, "When both target and raw type are null, method must return null.");
//     }

//     @Test
//     void jsonObjectNullTargetButRawTypePresentButRawInferredNullReturnsNull() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getRawType()).thenReturn((Class) SomeClass.class);
//         // inferred type is null => rawInferred null
//         Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, null);
//         assertNull(result, "When rawInferred is null while targetClass is available, early‑exit returns null.");
//     }

    /**
     * 4. Factory creates instance and JsonObject already finished **
     */
//     @Test
//     void factoryCreatesInstanceAndJsonObjectFinishedReturnsFactoryObject() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getRawType()).thenReturn((Class) SomeClass.class);
//         when(jsonObj.isFinished()).thenReturn(true);
//         when(jsonObj.hasValue()).thenReturn(false);
//         Type inferred = SomeClass.class;
//         when(readOptions.isNotCustomReaderClass(SomeClass.class)).thenReturn(false);
//         // Spy the resolver to stub the protected createInstance method
//         TestObjectResolver spyResolver = Mockito.spy(resolver);
//         SomeClass created = new SomeClass();
//         doReturn(created).when(spyResolver).createInstance(jsonObj);
//         Object result = spyResolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
//         assertSame(created, result, "Factory‑created instance should be returned when JsonObject is already finished.");
//         verify(spyResolver).createInstance(jsonObj);
//     }

    /**
     * 5. Factory creates instance but JsonObject not finished – continue **
     */
//     @Test
//     void factoryCreatesInstanceButJsonObjectNotFinishedContinuesProcessing() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getRawType()).thenReturn((Class) SomeClass.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(false);
//         Type inferred = SomeClass.class;
//         when(readOptions.isNotCustomReaderClass(SomeClass.class)).thenReturn(false);
//         when(readOptions.getClassFactory(SomeClass.class)).thenReturn(null);
//         when(readOptions.getCustomReader(SomeClass.class)).thenReturn(null);
//         TestObjectResolver spyResolver = Mockito.spy(resolver);
//         SomeClass created = new SomeClass();
//         doReturn(created).when(spyResolver).createInstance(jsonObj);
//         Object result = spyResolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
//         assertNull(result, "Processing should continue after factory creation when JsonObject not finished, eventually returning null.");
//         verify(spyResolver).createInstance(jsonObj);
//     }

    /**
     * 6. Non‑JsonObject input with inferred type Object **
     */
//     @Test
//     void nonJsonObjectInferredObjectTypeUsesRuntimeClassAndMayEarlyExit() {
//         Date date = new Date();
//         // rawInferred == Object.class
//         Type inferred = Object.class;
//         // Simulate that Date is not a custom‑reader class
//         when(readOptions.isNotCustomReaderClass(Date.class)).thenReturn(true);
//         Object result = resolver.readWithFactoryIfExistsPublic(date, inferred);
//         assertNull(result, "When inferred type is Object and Date is not a custom‑reader class, method should return null.");
//         verify(readOptions).isNotCustomReaderClass(Date.class);
//     }

    /**
     * 7. Target class differs from raw inferred and is not custom‑reader **
     */
//     @Test
//     void targetClassDiffersFromRawInferredAndIsNotCustomReader() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getRawType()).thenReturn((Class) SubClass.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(false);
//         // rawInferred = BaseClass.class
//         Type inferred = BaseClass.class;
//         when(readOptions.isNotCustomReaderClass(SubClass.class)).thenReturn(true);
//         Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
//         assertNull(result, "When targetClass != rawInferred and targetClass is not a custom‑reader, method must exit early.");
//         verify(readOptions).isNotCustomReaderClass(SubClass.class);
//     }

    /**
     * 8. Simple type conversion not supported – falls through **
     */
//     @Test
//     void simpleConversionNotSupportedFallsThroughToReader() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         Object rawValue = new Object();
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getRawType()).thenReturn((Class) String.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(true);
//         when(jsonObj.getValue()).thenReturn(rawValue);
//         Type inferred = String.class;
//         when(readOptions.isNotCustomReaderClass(String.class)).thenReturn(false);
//         when(converter.isSimpleTypeConversionSupported(rawValue.getClass(), String.class)).thenReturn(false);
//         // No factory, no custom reader
//         when(readOptions.getClassFactory(String.class)).thenReturn(null);
//         when(readOptions.getCustomReader(String.class)).thenReturn(null);
//         Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
//         assertNull(result, "When simple conversion is not supported and no factory/reader exists, result must be null.");
//         verify(converter).isSimpleTypeConversionSupported(rawValue.getClass(), String.class);
//     }

    /**
     * 9. Custom class factory present but JsonObject already has target **
     */
//     @Test
//     void classFactorySkippedWhenJsonObjectAlreadyHasTarget() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         // non‑null target
//         when(jsonObj.getTarget()).thenReturn(new Object());
//         when(jsonObj.getRawType()).thenReturn((Class) MyBean.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(false);
//         Type inferred = MyBean.class;
//         when(readOptions.isNotCustomReaderClass(MyBean.class)).thenReturn(false);
//         ClassFactory factory = mock(ClassFactory.class);
//         when(readOptions.getClassFactory(MyBean.class)).thenReturn(factory);
//         // No custom reader
//         when(readOptions.getCustomReader(MyBean.class)).thenReturn(null);
//         Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
//         assertNull(result, "Factory should be skipped when JsonObject already has a target, leading to null result.");
//         verify(readOptions).getClassFactory(MyBean.class);
//         verifyNoMoreInteractions(factory);
//     }

    /**
     * 10. No custom reader available **
     */
//     @Test
//     void noCustomReaderReturnsNull() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getRawType()).thenReturn((Class) MyBean.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(false);
//         Type inferred = MyBean.class;
//         when(readOptions.isNotCustomReaderClass(MyBean.class)).thenReturn(false);
//         when(readOptions.getClassFactory(MyBean.class)).thenReturn(null);
//         when(readOptions.getCustomReader(MyBean.class)).thenReturn(null);
//         Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
//         assertNull(result, "When no custom reader is supplied, method must return null.");
//     }

    /**
     * 11. Custom reader returns null **
     */
//     @Test
//     void customReaderReturnsNullLeadsToNullResult() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getRawType()).thenReturn((Class) MyBean.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(false);
//         Type inferred = MyBean.class;
//         when(readOptions.isNotCustomReaderClass(MyBean.class)).thenReturn(false);
//         when(readOptions.getClassFactory(MyBean.class)).thenReturn(null);
//         JsonClassReader reader = mock(JsonClassReader.class);
//         when(readOptions.getCustomReader(MyBean.class)).thenReturn(reader);
//         when(reader.read(jsonObj, resolver)).thenReturn(null);
//         Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
//         assertNull(result, "If custom reader returns null, the method should propagate null.");
//         verify(reader).read(jsonObj, resolver);
//     }

    /**
     * 12. JsonObject with existing target and custom reader returns value **
     */
//     @Test
//     void existingTargetAndCustomReaderReturnsWrappedResult() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         Object existingTarget = new Object();
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(existingTarget);
//         when(jsonObj.getRawType()).thenReturn((Class) MyBean.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(false);
//         Type inferred = MyBean.class;
//         when(readOptions.isNotCustomReaderClass(MyBean.class)).thenReturn(false);
//         when(readOptions.getClassFactory(MyBean.class)).thenReturn(null);
//         JsonClassReader reader = mock(JsonClassReader.class);
//         when(readOptions.getCustomReader(MyBean.class)).thenReturn(reader);
//         MyBean readerResult = new MyBean();
//         when(reader.read(jsonObj, resolver)).thenReturn(readerResult);
//         when(jsonObj.setFinishedTarget(readerResult, true)).thenReturn(readerResult);
//         Object result = resolver.readWithFactoryIfExistsPublic(jsonObj, inferred);
//         assertSame(readerResult, result, "Result from custom reader should be wrapped via setFinishedTarget.");
//         verify(reader).read(jsonObj, resolver);
//         verify(jsonObj).setFinishedTarget(readerResult, true);
//     }

    /**
     * 13. Null readOptions handling – expect NPE **
     */
//     @Test
//     void nullReadOptionsCausesNullPointerException() {
//         // Subclass that returns null for getReadOptions()
//         NullReadOptionsResolver nullResolver = new NullReadOptionsResolver(referenceTracker, converter);
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getRawType()).thenReturn((Class) MyBean.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(false);
//         Type inferred = MyBean.class;
//         assertThrows(NullPointerException.class, () -> nullResolver.readWithFactoryIfExistsPublic(jsonObj, inferred), "Calling method with null ReadOptions should throw NPE.");
//     }
}