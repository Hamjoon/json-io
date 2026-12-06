import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.util.convert.Converter;

@ExtendWith(MockitoExtension.class)
class ObjectResolver_readWithFactoryIfExists_Test {

    /**
     * Mocks shared by several tests **
     */
    @Mock
//     ReadOptions readOptions;

    @Mock
//     ReferenceTracker referenceTracker;

    @Mock
    Converter converter;

    /* --------------------------------------------------------------------- *
     *  Testable concrete resolver                                           *
     * --------------------------------------------------------------------- */
//     static class TestableObjectResolver extends ObjectResolver {

//         private final ReadOptions ro;

        private final Converter cv;

//         private final JsonReader.ClassFactory classFactory;

//         private final JsonReader.JsonClassReader jsonClassReader;

        private final Object factoryCreated;

        private final Object classFactoryCreated;

//         TestableObjectResolver(ReadOptions ro, ReferenceTracker rt, Converter cv, JsonReader.ClassFactory classFactory, JsonReader.JsonClassReader jsonClassReader, Object factoryCreated, Object classFactoryCreated) {
            super(ro, rt, cv);
            this.ro = ro;
            this.cv = cv;
            this.classFactory = classFactory;
            this.jsonClassReader = jsonClassReader;
            this.factoryCreated = factoryCreated;
            this.classFactoryCreated = classFactoryCreated;
        }

//         @Override
//         protected ReadOptions getReadOptions() {
//             return ro;
//         }

//         @Override
//         protected Converter getConverter() {
//             return cv;
//         }

//         @Override
//         protected Object createInstance(JsonObject jsonObj) {
//             return factoryCreated;
//         }

//         @Override
//         protected Object createInstanceUsingClassFactory(Class<?> c, JsonObject jsonObj) {
//             return classFactoryCreated;
//         }

//         @Override
//         protected JsonReader.ClassFactory getClassFactory(Class<?> c) {
//             return classFactory;
//         }

//         @Override
//         protected JsonReader.JsonClassReader getCustomReader(Class<?> c) {
//             return jsonClassReader;
//         }
    }

    /* --------------------------------------------------------------------- *
     *  Helper classes used only for type inference in the tests            *
     * --------------------------------------------------------------------- */
    static class SomeClass {
    }

    static class MyBean {
    }

    static class Unhandled {
    }

    static class CustomHandled {
    }

    static class ExistingBean {
    }

    static class SomeCustomClass {
    }

    static class PartiallyFinished {
    }

    static class ExcludedClass {
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        clearInvocations(readOptions, referenceTracker, converter);
    }

    /**
     * Helper to build a resolver with the desired stubs **
     */
//     private com.cedarsoftware.io.ObjectResolver buildResolver(ReadOptions ro, JsonReader.ClassFactory cf, JsonReader.JsonClassReader cr, Object factoryCreated, Object classFactoryCreated) {
//         return new TestableObjectResolver(ro, referenceTracker, converter, cf, cr, factoryCreated, classFactoryCreated);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_nullObject_throwsException() {
//         ObjectResolver resolver = buildResolver(readOptions, null, null, null, null);
//         assertThrows(JsonIoException.class, () -> resolver.readWithFactoryIfExists(null, Object.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_nonJsonObject_noInferredType_returnsNull() {
//         ObjectResolver resolver = buildResolver(readOptions, null, null, null, null);
//         assertNull(resolver.readWithFactoryIfExists(42L, null));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_jsonObjectIsReference_returnsNull() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(true);
//         ObjectResolver resolver = buildResolver(readOptions, null, null, null, null);
//         assertNull(resolver.readWithFactoryIfExists(jsonObj, String.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_factoryCreatesFinishedInstance_returnsFactoryObject() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getJavaType()).thenReturn(String.class);
//         when(jsonObj.isFinished()).thenReturn(true);
//         when(readOptions.isNotCustomReaderClass(String.class)).thenReturn(false);
//         when(readOptions.getClassFactory(String.class)).thenReturn(null);
//         when(readOptions.getCustomReader(String.class)).thenReturn(null);
//         Object factoryCreated = new String("factory");
//         ObjectResolver resolver = buildResolver(readOptions, null, null, factoryCreated, null);
//         Object result = resolver.readWithFactoryIfExists(jsonObj, null);
//         assertSame(factoryCreated, result);
//         verify(jsonObj).setFinishedTarget(factoryCreated, true);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_classFactoryCreatesInstance_returnsFactoryObject() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getJavaType()).thenReturn(String.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.setFinishedTarget(any(), eq(true))).thenAnswer(i -> i.getArgument(0));
//         when(readOptions.isNotCustomReaderClass(String.class)).thenReturn(false);
//         JsonReader.ClassFactory classFactory = mock(JsonReader.ClassFactory.class);
//         when(readOptions.getClassFactory(String.class)).thenReturn(classFactory);
//         when(readOptions.getCustomReader(String.class)).thenReturn(null);
//         Object classFactoryCreated = new String("classFactory");
//         ObjectResolver resolver = buildResolver(readOptions, classFactory, null, null, classFactoryCreated);
//         Object result = resolver.readWithFactoryIfExists(jsonObj, null);
//         assertSame(classFactoryCreated, result);
//         verify(jsonObj).setFinishedTarget(classFactoryCreated, true);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_customReaderUsed_returnsReaderObject() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getJavaType()).thenReturn(String.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.setFinishedTarget(any(), eq(true))).thenAnswer(i -> i.getArgument(0));
//         when(readOptions.isNotCustomReaderClass(String.class)).thenReturn(false);
//         when(readOptions.getClassFactory(String.class)).thenReturn(null);
//         JsonReader.JsonClassReader customReader = mock(JsonReader.JsonClassReader.class);
//         Object readerResult = new String("readByCustomReader");
//         when(customReader.read(any(), any())).thenReturn(readerResult);
//         when(readOptions.getCustomReader(String.class)).thenReturn(customReader);
//         ObjectResolver resolver = buildResolver(readOptions, null, customReader, null, null);
//         Object result = resolver.readWithFactoryIfExists(jsonObj, null);
//         assertSame(readerResult, result);
//         verify(jsonObj).setFinishedTarget(readerResult, true);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_converterConversionUsed_returnsConvertedObject() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getJavaType()).thenReturn(Integer.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(true);
//         when(jsonObj.getValue()).thenReturn("123");
//         when(readOptions.isNotCustomReaderClass(Integer.class)).thenReturn(false);
//         when(readOptions.getClassFactory(Integer.class)).thenReturn(null);
//         when(readOptions.getCustomReader(Integer.class)).thenReturn(null);
//         when(converter.isConversionSupportedFor(String.class, Integer.class)).thenReturn(true);
//         when(converter.convert("123", Integer.class)).thenReturn(123);
//         ObjectResolver resolver = buildResolver(readOptions, null, null, null, null);
//         Object result = resolver.readWithFactoryIfExists(jsonObj, null);
//         assertEquals(123, result);
//         verify(jsonObj).setFinishedTarget(123, true);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_inferredTypeExcluded_returnsNull() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(readOptions.isNotCustomReaderClass(SomeClass.class)).thenReturn(true);
//         ObjectResolver resolver = buildResolver(readOptions, null, null, null, null);
//         assertNull(resolver.readWithFactoryIfExists(jsonObj, SomeClass.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_jsonObjectNullTargetAndNoJavaType_returnsNull() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getJavaType()).thenReturn(null);
//         when(readOptions.isNotCustomReaderClass(SomeClass.class)).thenReturn(false);
//         ObjectResolver resolver = buildResolver(readOptions, null, null, null, null);
//         assertNull(resolver.readWithFactoryIfExists(jsonObj, SomeClass.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_jsonObjectNullTargetJavaTypeInferredNull_returnsNull() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getJavaType()).thenReturn(String.class);
//         ObjectResolver resolver = buildResolver(readOptions, null, null, null, null);
//         assertNull(resolver.readWithFactoryIfExists(jsonObj, null));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_noCustomReader_returnsNull() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getJavaType()).thenReturn(Unhandled.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(false);
//         when(readOptions.isNotCustomReaderClass(Unhandled.class)).thenReturn(false);
//         when(readOptions.getClassFactory(Unhandled.class)).thenReturn(null);
//         when(readOptions.getCustomReader(Unhandled.class)).thenReturn(null);
//         ObjectResolver resolver = buildResolver(readOptions, null, null, null, null);
//         assertNull(resolver.readWithFactoryIfExists(jsonObj, Unhandled.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_customReaderReturnsNull_returnsNull() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getJavaType()).thenReturn(CustomHandled.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(readOptions.isNotCustomReaderClass(CustomHandled.class)).thenReturn(false);
//         when(readOptions.getClassFactory(CustomHandled.class)).thenReturn(null);
//         JsonReader.JsonClassReader customReader = mock(JsonReader.JsonClassReader.class);
//         when(customReader.read(any(), any())).thenReturn(null);
//         when(readOptions.getCustomReader(CustomHandled.class)).thenReturn(customReader);
//         ObjectResolver resolver = buildResolver(readOptions, null, customReader, null, null);
//         assertNull(resolver.readWithFactoryIfExists(jsonObj, null));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_nonJsonObject_inferredObjectExcluded_returnsNull() {
//         SomeCustomClass instance = new SomeCustomClass();
//         when(readOptions.isNotCustomReaderClass(SomeCustomClass.class)).thenReturn(true);
//         ObjectResolver resolver = buildResolver(readOptions, null, null, null, null);
//         assertNull(resolver.readWithFactoryIfExists(instance, Object.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_jsonObjectWithExistingTarget_skipsClassFactory() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         ExistingBean existing = new ExistingBean();
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(existing);
//         when(jsonObj.getJavaType()).thenReturn(MyBean.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.setFinishedTarget(any(), eq(true))).thenAnswer(i -> i.getArgument(0));
//         when(readOptions.isNotCustomReaderClass(MyBean.class)).thenReturn(false);
//         JsonReader.ClassFactory classFactory = mock(JsonReader.ClassFactory.class);
//         when(readOptions.getClassFactory(MyBean.class)).thenReturn(classFactory);
//         when(readOptions.getCustomReader(MyBean.class)).thenReturn(null);
//         ObjectResolver resolver = buildResolver(readOptions, classFactory, null, null, null);
//         assertNull(resolver.readWithFactoryIfExists(jsonObj, null));
//         verifyNoInteractions(classFactory);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_jsonObjectWithExistingTarget_customReaderInvoked() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         ExistingBean existing = new ExistingBean();
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(existing);
//         when(jsonObj.getJavaType()).thenReturn(ExistingBean.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.setFinishedTarget(any(), eq(true))).thenAnswer(i -> i.getArgument(0));
//         when(readOptions.isNotCustomReaderClass(ExistingBean.class)).thenReturn(false);
//         when(readOptions.getClassFactory(ExistingBean.class)).thenReturn(null);
//         JsonReader.JsonClassReader customReader = mock(JsonReader.JsonClassReader.class);
//         ExistingBean readerResult = new ExistingBean();
//         when(customReader.read(any(), any())).thenReturn(readerResult);
//         when(readOptions.getCustomReader(ExistingBean.class)).thenReturn(customReader);
//         ObjectResolver resolver = buildResolver(readOptions, null, customReader, null, null);
//         Object result = resolver.readWithFactoryIfExists(jsonObj, null);
//         assertSame(readerResult, result);
//         verify(jsonObj).setFinishedTarget(readerResult, true);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_nonJsonObject_conversionUnsupported_returnsNull() {
//         when(readOptions.isNotCustomReaderClass(Integer.class)).thenReturn(false);
//         ObjectResolver resolver = buildResolver(readOptions, null, null, null, null);
//         when(converter.isConversionSupportedFor(Boolean.class, Integer.class)).thenReturn(false);
//         assertNull(resolver.readWithFactoryIfExists(Boolean.TRUE, Integer.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_conversionYieldsNull_returnsNull() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getJavaType()).thenReturn(String.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(true);
//         when(jsonObj.getValue()).thenReturn(null);
//         when(jsonObj.setFinishedTarget(any(), eq(true))).thenAnswer(i -> i.getArgument(0));
//         when(readOptions.isNotCustomReaderClass(String.class)).thenReturn(false);
//         when(readOptions.getClassFactory(String.class)).thenReturn(null);
//         when(readOptions.getCustomReader(String.class)).thenReturn(null);
//         when(converter.isConversionSupportedFor(null, String.class)).thenReturn(true);
//         when(converter.convert(null, String.class)).thenReturn(null);
//         ObjectResolver resolver = buildResolver(readOptions, null, null, null, null);
//         assertNull(resolver.readWithFactoryIfExists(jsonObj, null));
//         verify(jsonObj).setFinishedTarget(null, true);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_classFactoryPartial_thenCustomReaderUsed() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getJavaType()).thenReturn(PartiallyFinished.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.setFinishedTarget(any(), eq(true))).thenAnswer(i -> i.getArgument(0));
//         when(readOptions.isNotCustomReaderClass(PartiallyFinished.class)).thenReturn(false);
//         JsonReader.ClassFactory classFactory = mock(JsonReader.ClassFactory.class);
//         when(readOptions.getClassFactory(PartiallyFinished.class)).thenReturn(classFactory);
//         when(readOptions.getCustomReader(PartiallyFinished.class)).thenReturn(null);
//         JsonReader.JsonClassReader customReader = mock(JsonReader.JsonClassReader.class);
//         CustomHandled customResult = new CustomHandled();
//         when(customReader.read(any(), any())).thenReturn(customResult);
//         when(readOptions.getCustomReader(PartiallyFinished.class)).thenReturn(customReader);
//         ObjectResolver resolver = buildResolver(readOptions, classFactory, customReader, null, null);
//         Object result = resolver.readWithFactoryIfExists(jsonObj, null);
//         assertSame(customResult, result);
//         verify(jsonObj).setFinishedTarget(customResult, true);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_inferredObjectClassEarlyExclusion_returnsNull() {
//         ExcludedClass obj = new ExcludedClass();
//         when(readOptions.isNotCustomReaderClass(ExcludedClass.class)).thenReturn(true);
//         ObjectResolver resolver = buildResolver(readOptions, null, null, null, null);
//         assertNull(resolver.readWithFactoryIfExists(obj, Object.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_nullReadOptions_throwsNPE() {
//         ObjectResolver resolver = new ObjectResolver(null, referenceTracker, converter) {
// 
//             @Override
//             protected ReadOptions getReadOptions() {
//                 return null;
//             }
//         };
//         JsonObject jsonObj = mock(JsonObject.class);
//         assertThrows(NullPointerException.class, () -> resolver.readWithFactoryIfExists(jsonObj, String.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_nullConverter_throwsNPE() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getJavaType()).thenReturn(Integer.class);
//         when(jsonObj.hasValue()).thenReturn(true);
//         when(jsonObj.getValue()).thenReturn("123");
//         when(readOptions.isNotCustomReaderClass(Integer.class)).thenReturn(false);
//         when(readOptions.getClassFactory(Integer.class)).thenReturn(null);
//         when(readOptions.getCustomReader(Integer.class)).thenReturn(null);
//         ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, null) {
// 
//             @Override
//             protected ReadOptions getReadOptions() {
//                 return readOptions;
//             }
//         };
//         assertThrows(NullPointerException.class, () -> resolver.readWithFactoryIfExists(jsonObj, null));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_converterThrowsRuntimeException_propagates() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getJavaType()).thenReturn(Integer.class);
//         when(jsonObj.hasValue()).thenReturn(true);
//         when(jsonObj.getValue()).thenReturn("abc");
//         when(readOptions.isNotCustomReaderClass(Integer.class)).thenReturn(false);
//         when(readOptions.getClassFactory(Integer.class)).thenReturn(null);
//         when(readOptions.getCustomReader(Integer.class)).thenReturn(null);
//         when(converter.isConversionSupportedFor(String.class, Integer.class)).thenReturn(true);
//         when(converter.convert("abc", Integer.class)).thenThrow(new NumberFormatException("For input string: \"abc\""));
//         ObjectResolver resolver = buildResolver(readOptions, null, null, null, null);
//         assertThrows(NumberFormatException.class, () -> resolver.readWithFactoryIfExists(jsonObj, null));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_classFactoryThrowsRuntimeException_propagates() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getJavaType()).thenReturn(MyBean.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(readOptions.isNotCustomReaderClass(MyBean.class)).thenReturn(false);
//         JsonReader.ClassFactory classFactory = mock(JsonReader.ClassFactory.class);
//         when(readOptions.getClassFactory(MyBean.class)).thenReturn(classFactory);
//         when(readOptions.getCustomReader(MyBean.class)).thenReturn(null);
//         ObjectResolver resolver = new TestableObjectResolver(readOptions, referenceTracker, converter, classFactory, null, null, null) {
// 
//             @Override
//             protected Object createInstanceUsingClassFactory(Class<?> c, JsonObject jsonObj) {
//                 throw new IllegalStateException("Factory failure");
//             }
//         };
//         assertThrows(IllegalStateException.class, () -> resolver.readWithFactoryIfExists(jsonObj, null));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_customReaderThrowsRuntimeException_propagates() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getJavaType()).thenReturn(CustomHandled.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(readOptions.isNotCustomReaderClass(CustomHandled.class)).thenReturn(false);
//         when(readOptions.getClassFactory(CustomHandled.class)).thenReturn(null);
//         JsonReader.JsonClassReader customReader = mock(JsonReader.JsonClassReader.class);
//         when(customReader.read(any(), any())).thenThrow(new IllegalArgumentException("Bad data"));
//         when(readOptions.getCustomReader(CustomHandled.class)).thenReturn(customReader);
//         ObjectResolver resolver = buildResolver(readOptions, null, customReader, null, null);
//         assertThrows(IllegalArgumentException.class, () -> resolver.readWithFactoryIfExists(jsonObj, null));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_jsonObjectIsReferenceThrowsRuntimeException_propagates() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenThrow(new IllegalStateException("boom"));
//         ObjectResolver resolver = buildResolver(readOptions, null, null, null, null);
//         assertThrows(IllegalStateException.class, () -> resolver.readWithFactoryIfExists(jsonObj, null));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_jsonObjectGetJavaTypeThrowsRuntimeException_propagates() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getJavaType()).thenThrow(new IllegalStateException("type error"));
//         ObjectResolver resolver = buildResolver(readOptions, null, null, null, null);
//         assertThrows(IllegalStateException.class, () -> resolver.readWithFactoryIfExists(jsonObj, SomeClass.class));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_jsonObjectNoValue_customReaderProvidesObject() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getJavaType()).thenReturn(CustomHandled.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(false);
//         when(jsonObj.setFinishedTarget(any(), eq(true))).thenAnswer(i -> i.getArgument(0));
//         when(readOptions.isNotCustomReaderClass(CustomHandled.class)).thenReturn(false);
//         when(readOptions.getClassFactory(CustomHandled.class)).thenReturn(null);
//         JsonReader.JsonClassReader customReader = mock(JsonReader.JsonClassReader.class);
//         CustomHandled customObj = new CustomHandled();
//         when(customReader.read(any(), any())).thenReturn(customObj);
//         when(readOptions.getCustomReader(CustomHandled.class)).thenReturn(customReader);
//         ObjectResolver resolver = buildResolver(readOptions, null, customReader, null, null);
//         Object result = resolver.readWithFactoryIfExists(jsonObj, null);
//         assertSame(customObj, result);
//         verify(jsonObj).setFinishedTarget(customObj, true);
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_jsonObjectNoValueNoConversionNoReader_returnsNull() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getJavaType()).thenReturn(Unhandled.class);
//         when(jsonObj.isFinished()).thenReturn(false);
//         when(jsonObj.hasValue()).thenReturn(false);
//         when(readOptions.isNotCustomReaderClass(Unhandled.class)).thenReturn(false);
//         when(readOptions.getClassFactory(Unhandled.class)).thenReturn(null);
//         when(readOptions.getCustomReader(Unhandled.class)).thenReturn(null);
//         ObjectResolver resolver = buildResolver(readOptions, null, null, null, null);
//         assertNull(resolver.readWithFactoryIfExists(jsonObj, null));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void readWithFactoryIfExists_jsonObjectWithAtTypeAndNullInferredType_returnsNull() {
//         JsonObject jsonObj = mock(JsonObject.class);
//         when(jsonObj.isReference()).thenReturn(false);
//         when(jsonObj.getTarget()).thenReturn(null);
//         when(jsonObj.getJavaType()).thenReturn(String.class);
//         ObjectResolver resolver = buildResolver(readOptions, null, null, null, null);
//         assertNull(resolver.readWithFactoryIfExists(jsonObj, null));
//     }
}