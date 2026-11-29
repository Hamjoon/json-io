package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class ObjectResolver_readWithFactoryIfExists_6_SBTest {

    // Helper subclass that supplies the mocked collaborators to ObjectResolver.
    private static class TestResolver extends ObjectResolver {
        private final ReadOptions readOptions;
        private final Converter converter;
        private final ReferenceTracker referenceTracker;

        TestResolver(ReadOptions readOptions,
                     ReferenceTracker referenceTracker,
                     Converter converter) {
            // ObjectResolver has a constructor (ReadOptions, ReferenceTracker, Converter)
            super(readOptions, referenceTracker, converter);
            this.readOptions = readOptions;
            this.referenceTracker = referenceTracker;
            this.converter = converter;
        }

        @Override
        public ReadOptions getReadOptions() {
            return readOptions;
        }

        @Override
        public Converter getConverter() {
            return converter;
        }
    }

    @Test
    public void testReadWithFactoryIfExists() throws Exception {
        // ----- Arrange -----
        // Mock JsonObject that will be passed as the source object.
        JsonObject jsonObjMock = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObjMock.isReference()).thenReturn(false);
        Mockito.when(jsonObjMock.getTarget()).thenReturn(null);
        Mockito.when(jsonObjMock.getRawType()).thenReturn((Class<?>) String.class);
        Mockito.when(jsonObjMock.hasValue()).thenReturn(true);
        Mockito.when(jsonObjMock.getValue()).thenReturn("test");
        // setFinishedTarget should return a sentinel value we can assert on.
        String sentinel = "finished";
        Mockito.when(jsonObjMock.setFinishedTarget(Mockito.any(), Mockito.eq(true)))
               .thenReturn(sentinel);
        // isFinished is not consulted after simple conversion, but set to false for completeness.
        Mockito.when(jsonObjMock.isFinished()).thenReturn(false);

        // Mock ReadOptions – all class‑reader checks return false (i.e., allow custom handling).
        ReadOptions readOptionsMock = Mockito.mock(ReadOptions.class);
        Mockito.when(readOptionsMock.isNotCustomReaderClass(Mockito.any())).thenReturn(false);
        // No class factory or custom reader needed for this path.
        Mockito.when(readOptionsMock.getClassFactory(Mockito.any())).thenReturn(null);
        Mockito.when(readOptionsMock.getCustomReader(Mockito.any())).thenReturn(null);

        // Mock Converter – simple type conversion is supported and returns the original value.
        Converter converterMock = Mockito.mock(Converter.class);
        Mockito.when(converterMock.isSimpleTypeConversionSupported(String.class, String.class))
               .thenReturn(true);
        Mockito.when(converterMock.convert("test", String.class)).thenReturn("test");

        // Mock ReferenceTracker – not used in this particular flow but required by the constructor.
        ReferenceTracker referenceTrackerMock = Mockito.mock(ReferenceTracker.class);

        // Create the resolver under test.
        TestResolver resolver = new TestResolver(readOptionsMock, referenceTrackerMock, converterMock);

        // Use reflection to access the protected method.
        Method method = ObjectResolver.class.getDeclaredMethod(
                "readWithFactoryIfExists", Object.class, Type.class);
        method.setAccessible(true);

        // ----- Act -----
        Object result = method.invoke(resolver, jsonObjMock, String.class);

        // ----- Assert -----
        assertEquals("The method should return the sentinel object from setFinishedTarget",
                sentinel, result);
    }
}
