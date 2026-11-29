package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests the protected {@code traverseCollection(JsonObject)} method of {@link ObjectResolver}.
 * The test uses a concrete subclass that overrides the abstract/utility methods required by
 * {@code traverseCollection} so that the behaviour can be observed in isolation.
 */
public class ObjectResolver_traverseCollection_4_SBTest {

    @Test
    public void testTraverseCollection() throws Exception {
        // ----- prepare the collection that will receive the deserialized elements -----
        List<Object> targetList = new ArrayList<>();

        // ----- prepare the items that will be traversed -----
        Integer simpleInt = 5;                                 // simple type (supported)
        String[] array = new String[]{"a", "b"};               // array element
        JsonObject refJson = Mockito.mock(JsonObject.class);   // a reference element
        Mockito.when(refJson.getReferenceId()).thenReturn(1L);
        JsonObject regularJson = new JsonObject();             // a regular JsonObject element

        // ----- assemble the JsonObject that represents the collection -----
        JsonObject collectionJson = new JsonObject();
        collectionJson.setTarget(targetList);
        collectionJson.setItems(new Object[]{null, simpleInt, array, refJson, regularJson});
        // type is left null – elementType will default to Object.class

        // ----- create a resolver with all external collaborators stubbed -----
        TestResolver resolver = new TestResolver();

        // ----- invoke the protected method via reflection -----
        Method traverse = ObjectResolver.class
                .getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, collectionJson);

        // ----- verify the resulting collection contents -----
        assertEquals("Collection should contain five elements", 5, targetList.size());

        assertNull("First element should be null", targetList.get(0));
        assertEquals("Second element should be the simple integer", simpleInt, targetList.get(1));
        assertSame("Third element should be the original array instance", array, targetList.get(2));
        assertEquals("Fourth element should be the resolved reference target", "refTarget", targetList.get(3));
        assertEquals("Fifth element should be the regular object target", "regularTarget", targetList.get(4));
    }

    /**
     * Concrete subclass of {@link ObjectResolver} that overrides the abstract/utility
     * methods used by {@code traverseCollection}. All collaborators are mocked or
     * given deterministic behaviour so that the test can focus on the traversal logic.
     */
    static class TestResolver extends ObjectResolver {

        // ----- collaborators that ObjectResolver expects -----
        private final Converter mockConverter = Mockito.mock(Converter.class);
        private final References mockReferences = Mockito.mock(References.class);
        private final ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);

        TestResolver() {
            // Simple type conversion is supported only for Integer in this test.
            Mockito.when(mockConverter.isSimpleTypeConversionSupported(Mockito.any()))
                    .thenAnswer(invocation -> {
                        Class<?> cls = invocation.getArgument(0);
                        return Integer.class.equals(cls);
                    });

            // Reference handling – reference id 1 resolves to a JsonObject whose target is "refTarget".
            JsonObject refTarget = new JsonObject();
            refTarget.setTarget("refTarget");
            Mockito.when(mockReferences.getOrThrow(1L)).thenReturn(refTarget);

            // No class is considered non‑referenceable for this test.
            Mockito.when(mockReadOptions.isNonReferenceableClass(Mockito.any()))
                    .thenReturn(false);
        }

        @Override
        protected Converter getConverter() {
            return mockConverter;
        }

        @Override
        protected Object readWithFactoryIfExists(Object element, Class<?> rawClass) {
            // No custom factories are used in this test.
            return null;
        }

        @Override
        protected void createInstance(JsonObject jObj) {
            // For array elements we simply set the target to the raw array.
            // For regular JsonObject elements we set a sentinel target value.
            if (jObj.getItems() != null) {
                jObj.setTarget(jObj.getItems());          // array case
            } else {
                jObj.setTarget("regularTarget");          // regular object case
            }
        }

        @Override
        protected void push(JsonObject jObj) {
            // No stack handling needed for this isolated test.
        }

        @Override
        protected References getReferences() {
            return mockReferences;
        }

        @Override
        protected ReadOptions getReadOptions() {
            return mockReadOptions;
        }

        @Override
        protected void traverseSpecificType(JsonObject jObj) {
            // No further traversal required for the test scenario.
        }
    }

    // ----- Minimal stubs for the types used by ObjectResolver -----
    // The real library provides these; they are declared here only to make the test compile
    // without pulling in the full implementation.

    interface Converter {
        boolean isSimpleTypeConversionSupported(Class<?> cls);
    }

    interface References {
        JsonObject getOrThrow(Long ref);
    }

    interface ReadOptions {
        boolean isNonReferenceableClass(Class<?> cls);
    }
}
