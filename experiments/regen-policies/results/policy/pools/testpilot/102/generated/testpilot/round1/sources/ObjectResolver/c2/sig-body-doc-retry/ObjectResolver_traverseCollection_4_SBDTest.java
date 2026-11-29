package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for the protected {@code traverseCollection} method of {@link ObjectResolver}.
 * The test uses a concrete subclass that makes the method public and stubs out all
 * external collaborators so that the logic inside {@code traverseCollection} can be
 * exercised in isolation.
 */
public class ObjectResolver_traverseCollection_4_SBDTest {

    /**
     * Verify that a collection containing simple values (including {@code null})
     * is populated correctly by {@code traverseCollection}.
     */
    @Test
    public void testTraverseCollection() {
        // ----- arrange -------------------------------------------------------
        // a resolver with all external calls stubbed out
        TestResolver resolver = new TestResolver();

        // the JsonObject that represents the collection to be traversed
        JsonObject json = new JsonObject();
        List<Object> targetList = new ArrayList<>();
        json.setTarget(targetList);                     // the collection that will receive the items
        json.setItems(new Object[]{42, "hello", null}); // the raw items read from JSON
        json.setType(List.class);                      // raw type – element type defaults to Object

        // ----- act -----------------------------------------------------------
        resolver.traverseCollection(json);

        // ----- assert ---------------------------------------------------------
        assertEquals("The list should contain three elements", 3, targetList.size());
        assertEquals("First element should be the integer 42", 42, targetList.get(0));
        assertEquals("Second element should be the string \"hello\"", "hello", targetList.get(1));
        assertNull("Third element should be null", targetList.get(2));
    }

    /**
     * Concrete subclass of {@link ObjectResolver} that makes the protected
     * {@code traverseCollection} method public and provides no‑op or mocked
     * implementations for all collaborators used by the method.
     */
    private static class TestResolver extends ObjectResolver {

        private final Converter mockConverter = Mockito.mock(Converter.class);
        private final ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        private final ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);

        TestResolver() {
            // ObjectResolver's constructor requires ReadOptions, ReferenceTracker and Converter
            super(mockReadOptions, mockReferenceTracker, mockConverter);

            // The mock converter should claim to support simple‑type conversion for any class.
            Mockito.when(mockConverter.isSimpleTypeConversionSupported(
                    Mockito.any(Class.class), Mockito.any(Class.class)))
                    .thenReturn(true);

            // All classes are considered referenceable for this test.
            Mockito.when(mockReadOptions.isNonReferenceableClass(Mockito.any(Class.class)))
                    .thenReturn(false);
        }

        // expose the protected method for testing
        @Override
        public void traverseCollection(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }

        // ----- stubbed collaborators -----------------------------------------

        @Override
        public Converter getConverter() {
            return mockConverter;
        }

        @Override
        public Object readWithFactoryIfExists(Object element, Class<?> rawClass) {
            // No custom factories are used in this test.
            return null;
        }

        @Override
        public Object createInstance(JsonObject jObj) {
            // No actual object creation is required for simple types.
            return null;
        }

        @Override
        public void push(JsonObject jObj) {
            // No stack handling needed for this test.
        }

        @Override
        public References getReferences() {
            // No references are used for this test.
            return new References() {
                @Override
                public JsonObject getOrThrow(Long ref) {
                    throw new IllegalStateException("No references expected");
                }
            };
        }

        @Override
        public ReadOptions getReadOptions() {
            return mockReadOptions;
        }

        @Override
        public void traverseSpecificType(JsonObject jObj) {
            // No deep traversal needed for simple values.
        }
    }
}
