package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ObjectResolver_readWithFactoryIfExists_6_SBDTest {

    /** Simple POJO used for the test */
    public static class Dummy {
        private final String name;
        public Dummy(String name) { this.name = name; }
        public String getName() { return name; }
    }

    /**
     * Subclass of ObjectResolver that exposes the protected method and allows us to inject
     * mocked collaborators (ReadOptions, Converter, etc.).
     */
    private static class TestResolver extends ObjectResolver {
        private final ReadOptions readOptions;
        private final Converter converter;

        TestResolver(ReadOptions readOptions, Converter converter) {
            this.readOptions = readOptions;
            this.converter = converter;
        }

        @Override
        protected ReadOptions getReadOptions() {
            return readOptions;
        }

        @Override
        protected Converter getConverter() {
            return converter;
        }

        // expose the protected method for the test
        public Object callReadWithFactoryIfExists(Object o, Class<?> inferredType) {
            return super.readWithFactoryIfExists(o, inferredType);
        }
    }

    @Test
    public void testReadWithFactoryIfExists() {
        // ----- Arrange -------------------------------------------------------
        // Mock the ReadOptions that ObjectResolver uses
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        // Mock the Converter – not used in this particular path
        Converter mockConverter = Mockito.mock(Converter.class);

        // The class we are interested in
        Class<Dummy> targetClass = Dummy.class;

        // The custom reader that will be returned by the mocked ReadOptions
        JsonReader.JsonClassReader customReader = Mockito.mock(JsonReader.JsonClassReader.class);
        Dummy createdInstance = new Dummy("fromCustomReader");
        Mockito.when(customReader.read(Mockito.any(), Mockito.any()))
               .thenReturn(createdInstance);

        // Configure the mockReadOptions behavior
        // 1. No class is marked as "not a custom reader"
        Mockito.when(mockReadOptions.isNotCustomReaderClass(Mockito.any()))
               .thenReturn(false);
        // 2. No class factory is needed for this test
        Mockito.when(mockReadOptions.getClassFactory(targetClass))
               .thenReturn(null);
        // 3. Return our custom reader for the target class
        Mockito.when(mockReadOptions.getCustomReader(targetClass))
               .thenReturn(customReader);

        // Build a JsonObject that mimics what the parser would have produced
        JsonObject jsonObj = new JsonObject();
        jsonObj.setHintType(targetClass);          // tell the resolver the expected type
        jsonObj.setValue("ignored");               // value is irrelevant for the custom reader path

        // Create the resolver under test
        TestResolver resolver = new TestResolver(mockReadOptions, mockConverter);

        // ----- Act -----------------------------------------------------------
        Object result = resolver.callReadWithFactoryIfExists(jsonObj, targetClass);

        // ----- Assert --------------------------------------------------------
        assertNotNull("Result should not be null", result);
        assertThat("Result should be an instance of Dummy", result, instanceOf(Dummy.class));
        assertEquals("Dummy instance should contain the name set by the custom reader",
                     "fromCustomReader", ((Dummy) result).getName());

        // Verify that the custom reader was actually invoked
        Mockito.verify(customReader, Mockito.times(1))
               .read(Mockito.eq(jsonObj), Mockito.eq(resolver));
    }
}
