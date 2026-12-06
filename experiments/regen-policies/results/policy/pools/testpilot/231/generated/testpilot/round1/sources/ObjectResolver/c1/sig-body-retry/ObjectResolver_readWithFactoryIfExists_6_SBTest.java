package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Type;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ObjectResolver_readWithFactoryIfExists_6_SBTest {

    /**
     * Tests the {@code readWithFactoryIfExists} method for the simple‑type‑conversion
     * path. A {@link JsonObject} containing a {@code String} value is supplied together
     * with an inferred target type of {@code Integer}. The mocked {@link Converter}
     * reports that the conversion is supported and returns the expected {@code Integer}
     * instance. The method should therefore return the original {@link JsonObject}
     * (now marked as finished) and its target should be the converted value.
     */
    @Test
    public void testReadWithFactoryIfExists() {
        // ----- Arrange -------------------------------------------------------
        // Mock the ReadOptions used by ObjectResolver
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        // No class is considered a "not‑custom‑reader" for this test
        Mockito.when(mockReadOptions.isNotCustomReaderClass(Mockito.any()))
               .thenReturn(false);
        // No class factories or custom readers are present
        Mockito.when(mockReadOptions.getClassFactory(Mockito.any()))
               .thenReturn(null);
        Mockito.when(mockReadOptions.getCustomReader(Mockito.any()))
               .thenReturn(null);

        // Mock the ReferenceTracker required by ObjectResolver's constructor
        ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);

        // Mock the Converter used for simple type conversion
        Converter mockConverter = Mockito.mock(Converter.class);
        // The converter claims it can convert String -> Integer
        Mockito.when(mockConverter.isSimpleTypeConversionSupported(String.class, Integer.class))
               .thenReturn(true);
        // The actual conversion returns the Integer value 123
        Mockito.when(mockConverter.convert("123", Integer.class))
               .thenReturn(123);

        // Create a concrete resolver that supplies the mocks above
        TestResolver resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);

        // Build a JsonObject that holds the raw String value "123"
        // JsonObject in this version is immutable – use the constructor that sets
        // value, raw type and declared type.
        JsonObject json = new JsonObject("123", Integer.class, Integer.class);

        // ----- Act -----------------------------------------------------------
        Object result = resolver.callReadWithFactoryIfExists(json, Integer.class);

        // ----- Assert ---------------------------------------------------------
        // The method should return the same JsonObject instance
        assertSame("Result should be the original JsonObject", json, result);

        // After conversion the JsonObject should be marked as finished
        assertTrue("JsonObject should be marked as finished", json.isFinished());

        // The target stored inside the JsonObject must be the converted Integer
        assertThat("Converted target should be the Integer 123",
                json.getTarget(), is((Object) 123));
    }

    /**
     * Minimal concrete subclass of {@link ObjectResolver} that exposes the
     * protected {@code readWithFactoryIfExists} method for testing and injects
     * mocked collaborators.
     */
    private static class TestResolver extends ObjectResolver {
        private final ReadOptions readOptions;
        private final ReferenceTracker referenceTracker;
        private final Converter converter;

        TestResolver(ReadOptions readOptions,
                     ReferenceTracker referenceTracker,
                     Converter converter) {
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
        public ReferenceTracker getReferenceTracker() {
            return referenceTracker;
        }

        @Override
        public Converter getConverter() {
            return converter;
        }

        // Expose the protected method under a public name for the test
        public Object callReadWithFactoryIfExists(Object o, Type inferredType) {
            return super.readWithFactoryIfExists(o, inferredType);
        }

        // The factory‑creation helpers are not needed for this test; return null.
        @Override
        protected Object createInstance(JsonObject jsonObj) {
            return null;
        }

        @Override
        protected Object createInstanceUsingClassFactory(Class<?> targetClass, JsonObject jsonObj) {
            return null;
        }
    }
}
