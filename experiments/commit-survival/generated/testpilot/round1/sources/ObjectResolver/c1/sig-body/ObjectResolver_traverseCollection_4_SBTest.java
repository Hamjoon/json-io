package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Tests the protected {@code ObjectResolver#traverseCollection(JsonObject)} method.
 */
public class ObjectResolver_traverseCollection_4_SBTest {

    /** Simple enum used for the @enum test case. */
    public enum TestEnum { ONE, TWO }

    /**
     * Subclass of {@link ObjectResolver} that makes {@code traverseCollection}
     * publicly accessible and stubs out all side‑effects.
     */
    private static class TestResolver extends ObjectResolver {
        private final ReadOptions readOptions;

        TestResolver() {
            // The real ObjectResolver constructor expects three arguments.
            // Passing nulls is safe for this test because we override the
            // methods that would otherwise use them.
            super(null, null, null);
            // Stubbed ReadOptions – only the method used in the code path is needed.
            this.readOptions = Mockito.mock(ReadOptions.class);
            Mockito.when(readOptions.isNonReferenceableClass(Mockito.any())).thenReturn(false);
        }

        /** Expose the protected method for testing. */
        public void callTraverseCollection(JsonObject jsonObj) {
            super.traverseCollection(jsonObj);
        }

        // -----------------------------------------------------------------
        // Overridden collaborators – all are no‑ops or simple stubs.
        // -----------------------------------------------------------------
        @Override
        protected Object readWithFactoryIfExists(Object element, Object something) {
            return null; // no factories in this test
        }

        @Override
        protected void createInstance(JsonObject jObj) {
            // For array handling we would set the target, but this test does not use arrays.
        }

        @Override
        protected void push(JsonObject jObj) {
            // No stack needed for the test.
        }

        @Override
        protected Map<Long, JsonObject> getReferences() {
            return Collections.emptyMap(); // no references in this test
        }

        @Override
        protected ReadOptions getReadOptions() {
            return readOptions;
        }

        @Override
        protected void traverseSpecificType(JsonObject jObj) {
            // Not needed for the simple elements we test.
        }
    }

    @Test
    public void testTraverseCollection() {
        // --------------------------------------------------------------
        // Prepare a target collection and a JsonObject that mimics the
        // structure produced by the JSON parser.
        // --------------------------------------------------------------
        List<Object> target = new ArrayList<>();

        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(target);

        // Elements: String, Long, Boolean, Double, null, enum value (as String)
        Object[] items = new Object[] {
                "hello",
                123L,
                Boolean.TRUE,
                3.14,
                null,
                "ONE"
        };
        jsonObj.setJsonArray(items);

        // Declare that the collection holds enum values of TestEnum
        jsonObj.put("@enum", TestEnum.class.getName());

        // --------------------------------------------------------------
        // Execute the method under test.
        // --------------------------------------------------------------
        TestResolver resolver = new TestResolver();
        resolver.callTraverseCollection(jsonObj);

        // --------------------------------------------------------------
        // Verify that the collection now contains the expected values.
        // --------------------------------------------------------------
        assertEquals("Collection size should match number of items", items.length, target.size());

        assertEquals("hello", target.get(0));
        assertEquals(123L, target.get(1));
        assertEquals(Boolean.TRUE, target.get(2));
        assertEquals(3.14, target.get(3));
        assertNull(target.get(4));
        // The last element should be converted to the enum constant.
        assertEquals(TestEnum.ONE, target.get(5));

        // --------------------------------------------------------------
        // Verify that the JsonObject has been cleared to free memory.
        // --------------------------------------------------------------
        assertNull("JsonObject's internal array should be cleared after traversal",
                jsonObj.getJsonArray());
    }
}
