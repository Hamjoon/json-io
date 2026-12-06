package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Tests the protected {@code traverseCollection(JsonObject)} method of {@link ObjectResolver}.
 * The test creates a concrete subclass that exposes the method as {@code public} and supplies
 * minimal stub implementations for the abstract collaborators.
 */
public class ObjectResolver_traverseCollection_4_SBTest {

    /**
     * Simple concrete subclass that makes {@code traverseCollection} public and provides
     * stubbed collaborators required by the algorithm.
     */
    private static class TestResolver extends ObjectResolver {
        private final Converter converter = Mockito.mock(Converter.class);
        private final References references = Mockito.mock(References.class);
        private final ReadOptions readOptions = Mockito.mock(ReadOptions.class);

        TestResolver() {
            // Simple converter: treat any class as a simple type conversion.
            Mockito.when(converter.isSimpleTypeConversionSupported(Mockito.any(Class.class), Mockito.any(Class.class)))
                    .thenReturn(true);
            // ReadOptions: no class is considered non‑referenceable.
            Mockito.when(readOptions.isNonReferenceableClass(Mockito.any(Class.class))).thenReturn(false);
        }

        @Override
        protected Converter getConverter() {
            return converter;
        }

        @Override
        protected References getReferences() {
            return references;
        }

        @Override
        protected ReadOptions getReadOptions() {
            return readOptions;
        }

        // No‑op implementations for abstract helpers.
        @Override
        protected void createInstance(JsonObject jsonObj) {
            // For this test we never need to create a new instance.
        }

        @Override
        protected void push(JsonObject jsonObj) {
            // No‑op.
        }

        @Override
        protected void traverseSpecificType(JsonObject jsonObj) {
            // No‑op.
        }

        // Expose the protected method for testing.
        public void invokeTraverseCollection(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }
    }

    @Test
    public void testTraverseCollection() {
        // Prepare a target collection (ArrayList) that will receive the deserialized items.
        List<Object> target = new ArrayList<>();

        // Build a JsonObject that mimics the state after parsing a JSON array.
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(target);
        jsonObj.setItems(new Object[] { "hello", null, 42 });

        // Use a raw List type – the algorithm will fall back to Object for element type.
        jsonObj.setType(List.class);

        // Resolve the collection.
        TestResolver resolver = new TestResolver();
        resolver.invokeTraverseCollection(jsonObj);

        // Verify that the collection now contains the three elements in order.
        assertEquals(3, target.size());
        assertThat(target, Matchers.contains("hello", null, 42));
    }
}
