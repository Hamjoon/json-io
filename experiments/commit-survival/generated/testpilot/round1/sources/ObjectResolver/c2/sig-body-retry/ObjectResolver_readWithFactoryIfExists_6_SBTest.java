package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ObjectResolver_readWithFactoryIfExists_6_SBTest {

    /** Simple POJO used for the test */
    public static class Dummy {
        public String name = "dummy";
    }

    /**
     * Subclass of ObjectResolver that exposes the protected method and
     * supplies mocked collaborators.
     */
    private static class TestResolver extends ObjectResolver {
        private final ReadOptions readOptions;
        private final Converter converter;

        TestResolver(ReadOptions readOptions, ReferenceTracker referenceTracker, Converter converter) {
            super(readOptions, referenceTracker, converter);
            this.readOptions = readOptions;
            this.converter = converter;
        }

        // expose the protected method for the test
        Object invokeReadWithFactoryIfExists(Object o, Class<?> inferred) {
            return super.readWithFactoryIfExists(o, inferred);
        }

        @Override
        public ReadOptions getReadOptions() {
            return readOptions;
        }

        @Override
        public Converter getConverter() {
            return converter;
        }

        /**
         * Simulate a class‑factory that creates an instance and marks the
         * JsonObject as finished.
         */
        @Override
        protected <T> T createInstanceUsingClassFactory(Class<T> c, JsonObject jsonObj) {
            // the object the factory would create
            Dummy created = new Dummy();
            // mark the JsonObject as finished
            jsonObj.setFinishedTarget(created, true);
            @SuppressWarnings("unchecked")
            T result = (T) created;
            return result;
        }

        // other abstract methods are not used in this test
        @Override
        protected Object createInstance(JsonObject jsonObj) {
            return null;
        }

        @Override
        protected Object readWithFactoryIfExists(Object o, Class<?> inferredType) {
            // not used – we call the super implementation via invokeReadWithFactoryIfExists
            return null;
        }
    }

    @Test
    public void testReadWithFactoryIfExists() {
        // ----- arrange ---------------------------------------------------------
        // Mock the ReadOptions that ObjectResolver uses
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        // Mock the ReferenceTracker required by the ObjectResolver constructor
        ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);
        // The class we are testing with
        Class<Dummy> dummyClass = Dummy.class;

        // The resolver must think that Dummy is allowed to use a custom reader/factory
        Mockito.when(mockReadOptions.isNotCustomReaderClass(dummyClass)).thenReturn(false);
        // Provide a (mock) ClassFactory – the resolver will call our overridden
        // createInstanceUsingClassFactory, so the mock itself is not used directly.
        JsonReader.ClassFactory mockFactory = Mockito.mock(JsonReader.ClassFactory.class);
        Mockito.when(mockReadOptions.getClassFactory(dummyClass)).thenReturn(mockFactory);
        // No custom JsonClassReader – we want the factory path to be taken
        Mockito.when(mockReadOptions.getCustomReader(dummyClass)).thenReturn(null);

        // Mock the Converter – it will never be called in this scenario
        Converter mockConverter = Mockito.mock(Converter.class);

        // Build a JsonObject that represents the incoming JSON structure
        JsonObject jsonObj = new JsonObject();
        jsonObj.setHintType(dummyClass); // hint that the target type is Dummy
        // No target, no value – we are exercising the factory branch

        // Create the resolver under test
        TestResolver resolver = new TestResolver(mockReadOptions, mockReferenceTracker, mockConverter);

        // ----- act -------------------------------------------------------------
        Object result = resolver.invokeReadWithFactoryIfExists(jsonObj, dummyClass);

        // ----- assert ----------------------------------------------------------
        assertNotNull("Result must not be null", result);
        assertTrue("Result must be an instance of Dummy", result instanceof Dummy);
        Dummy dummyResult = (Dummy) result;
        assertEquals("Factory‑created Dummy should have default name", "dummy", dummyResult.name);

        // Verify that the JsonObject was marked as finished (the resolver checks this)
        assertTrue("JsonObject should be marked finished by the factory", jsonObj.isFinished());

        // Verify interactions with the mocked ReadOptions
        Mockito.verify(mockReadOptions).isNotCustomReaderClass(dummyClass);
        Mockito.verify(mockReadOptions).getClassFactory(dummyClass);
        Mockito.verify(mockReadOptions).getCustomReader(dummyClass);
    }
}
