package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Type;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * JUnit‑4 test suite for {@link MapResolver}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures extraction (documented in comments).</li>
 *   <li>Basic functional verification of each public / protected method.</li>
 *   <li>Edge‑case handling such as {@code null} arguments, empty collections, and
 *       different {@code suggestedType} values for {@code resolveArray}.</li>
 *   <li>Verification that {@code readWithFactoryIfExists} always returns {@code null}
 *       (the current implementation does not support factories for maps).</li>
 * </ul>
 */
public class MapResolverTest {

    /** Minimal concrete subclass exposing the protected constructor and allowing
     *  us to stub {@code createInstance} used by {@code resolveArray}. */
    private static class TestableMapResolver extends MapResolver {
        TestableMapResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
            super(ro, rt, cv);
        }

        /** Override {@code createInstance} to avoid the heavy Resolver logic.
         *  For a {@link JsonObject} whose {@code type} is a {@link Collection}
         *  we simply return a new {@link ArrayList}.  For all other cases we
         *  delegate to the default implementation (which creates arrays). */
        @Override
        protected Object createInstance(JsonObject jsonObj) {
            // The test only needs a predictable collection instance.
            // If the JsonObject is meant to represent a collection we return an ArrayList.
            // Otherwise we fall back to the super implementation (which creates arrays).
            try {
                // The JsonObject class has a package‑private {@code getRawType()} method.
                // Since we cannot call it directly, we inspect the hint we stored via
                // {@code setType} (the test sets it explicitly).
                java.lang.reflect.Field typeField = JsonObject.class.getDeclaredField("type");
                typeField.setAccessible(true);
                Object hint = typeField.get(jsonObj);
                if (hint instanceof Class && Collection.class.isAssignableFrom((Class<?>) hint)) {
                    return new ArrayList<>();
                }
            } catch (Exception ignored) {
                // If reflection fails we just let super handle it.
            }
            return super.createInstance(jsonObj);
        }

        // expose protected methods for testing via public wrappers
        public void callTraverseArray(JsonObject jo) { traverseArray(jo); }
        public void callTraverseCollection(JsonObject jo) { traverseCollection(jo); }
        public Object callResolveArray(Type suggestedType, List<Object> list) {
            return resolveArray(suggestedType, list);
        }
        public Object callReadWithFactoryIfExists(Object o, Type t) {
            return readWithFactoryIfExists(o, t);
        }
    }

    private TestableMapResolver resolver;
    private ReadOptions mockReadOptions;
    private ReferenceTracker mockRefTracker;
    private Converter mockConverter;

    @Before
    public void setUp() {
        mockReadOptions = Mockito.mock(ReadOptions.class);
        mockRefTracker   = Mockito.mock(ReferenceTracker.class);
        mockConverter    = Mockito.mock(Converter.class);

        // Default behaviour for the converter – support conversion only when source and target are the same.
        Mockito.when(mockConverter.isConversionSupportedFor(Mockito.any(Class.class), Mockito.any(Class.class)))
               .thenAnswer(invocation -> {
                   Class<?> src = invocation.getArgument(0);
                   Class<?> tgt = invocation.getArgument(1);
                   return src.equals(tgt);
               });
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any(Class.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        resolver = new TestableMapResolver(mockReadOptions, mockRefTracker, mockConverter);
    }

    // -------------------------------------------------------------------------
    //  1.  Public method signatures (extracted for documentation purposes)
    // -------------------------------------------------------------------------
    // public void traverseFields(final JsonObject jsonObj)
    // protected Object readWithFactoryIfExists(Object o, Type compType)
    // protected void traverseArray(JsonObject jsonObj)
    // protected void traverseCollection(JsonObject jsonObj)
    // protected Object resolveArray(Type suggestedType, List<Object> list)

    // -------------------------------------------------------------------------
    //  2.  Basic functional tests
    // -------------------------------------------------------------------------

    @Test
    public void testTraverseFieldsKeepsSimpleValues() {
        JsonObject json = new JsonObject();
        json.put("stringKey", "hello");
        json.put("longKey",   42L);
        json.put("nullKey",   null);

        resolver.traverseFields(json);

        assertEquals("hello", json.get("stringKey"));
        assertEquals(42L,    json.get("longKey"));
        assertNull(json.get("nullKey"));
    }

    @Test
    public void testReadWithFactoryIfExistsAlwaysReturnsNull() {
        Object result = resolver.callReadWithFactoryIfExists(new Object(), String.class);
        assertNull(result);
    }

    @Test
    public void testResolveArrayWithNullSuggestedTypeReturnsPlainObjectArray() {
        List<Object> list = Arrays.asList("a", "b", 3);
        Object result = resolver.callResolveArray(null, list);
        assertTrue(result instanceof Object[]);
        assertArrayEquals(new Object[]{"a", "b", 3}, (Object[]) result);
    }

    @Test
    public void testResolveArrayWithCollectionSuggestedTypeReturnsJsonObjectHoldingCollection() {
        List<Object> list = Arrays.asList(1, 2, 3);
        Object result = resolver.callResolveArray(ArrayList.class, list);
        assertTrue(result instanceof JsonObject);
        JsonObject jo = (JsonObject) result;

        // The overridden createInstance should have produced an ArrayList
        assertNotNull(jo.getTarget());
        assertTrue(jo.getTarget() instanceof Collection);
        Collection<?> coll = (Collection<?>) jo.getTarget();
        assertThat(coll, contains(1, 2, 3));
    }

    @Test
    public void testResolveArrayWithArraySuggestedTypeReturnsJsonObjectHoldingArray() {
        List<Object> list = Arrays.asList("x", "y");
        Object result = resolver.callResolveArray(String[].class, list);
        assertTrue(result instanceof JsonObject);
        JsonObject jo = (JsonObject) result;

        assertNotNull(jo.getTarget());
        assertTrue(jo.getTarget().getClass().isArray());
        assertEquals(2, java.lang.reflect.Array.getLength(jo.getTarget()));
        assertEquals("x", java.lang.reflect.Array.get(jo.getTarget(), 0));
        assertEquals("y", java.lang.reflect.Array.get(jo.getTarget(), 1));
    }

    // -------------------------------------------------------------------------
    //  3.  Edge‑case / exceptional scenarios
    // -------------------------------------------------------------------------

    @Test
    public void testTraverseFieldsWithEmptyJsonObjectDoesNothing() {
        JsonObject empty = new JsonObject(); // no entries
        resolver.traverseFields(empty);
        assertTrue(empty.isEmpty());
    }

    @Test
    public void testResolveArrayWithNonCollectionNonArrayTypeFallsBackToArrayCreation() {
        // Suggested type is Integer.class – not a collection, not an array.
        List<Object> list = Arrays.asList(10, 20);
        Object result = resolver.callResolveArray(Integer.class, list);
        assertTrue(result instanceof JsonObject);
        JsonObject jo = (JsonObject) result;
        assertNotNull(jo.getTarget());
        assertTrue(jo.getTarget().getClass().isArray());

        // Verify contents were transferred correctly.
        assertEquals(2, java.lang.reflect.Array.getLength(jo.getTarget()));
        assertEquals(10, java.lang.reflect.Array.get(jo.getTarget(), 0));
        assertEquals(20, java.lang.reflect.Array.get(jo.getTarget(), 1));
    }

    @Test
    public void testTraverseArrayHandlesNullElementsCorrectly() {
        // Build a JsonObject that represents an array with a null element.
        JsonObject jsonArray = new JsonObject();
        jsonArray.setItems(new Object[]{null, "foo"});
        jsonArray.setTarget(new Object[2]); // target array to be filled

        resolver.callTraverseArray(jsonArray);

        Object[] target = (Object[]) jsonArray.getTarget();
        assertNull(target[0]);
        assertEquals("foo", target[1]);
        assertTrue(jsonArray.isFinished);
    }

    @Test
    public void testTraverseCollectionHandlesEmptyCollectionGracefully() {
        JsonObject jsonColl = new JsonObject();
        jsonColl.setItems(new Object[0]); // no items
        jsonColl.setTarget(new ArrayList<>()); // empty list as target

        resolver.callTraverseCollection(jsonColl);

        Collection<?> col = (Collection<?>) jsonColl.getTarget();
        assertTrue(col.isEmpty());
        assertTrue(jsonColl.isFinished);
    }

    @Test
    public void testTraverseCollectionWithUnresolvedReferenceAddsPlaceholder() {
        // Simulate a JsonObject element that has a reference id but the referenced
        // object is not yet resolved.  The resolver should add a {@code null}
        // placeholder for a List (index‑able collection).
        JsonObject element = new JsonObject();
        // The JsonObject class does not expose a public setter for reference id,
        // but we can use reflection because the test resides in the same package.
        try {
            java.lang.reflect.Field refField = JsonObject.class.getDeclaredField("referenceId");
            refField.setAccessible(true);
            refField.set(element, 999L);
        } catch (Exception e) {
            fail("Failed to inject reference id via reflection: " + e);
        }

        // Mock the ReferenceTracker to throw when the id is requested (simulating
        // an unresolved reference).
        Mockito.when(mockRefTracker.getOrThrow(999L))
               .thenThrow(new IllegalStateException("Reference not found"));

        JsonObject jsonColl = new JsonObject();
        jsonColl.setItems(new Object[]{element});
        jsonColl.setTarget(new ArrayList<>()); // a List

        resolver.callTraverseCollection(jsonColl);

        List<?> list = (List<?>) jsonColl.getTarget();
        // The placeholder should be a null entry.
        assertEquals(1, list.size());
        assertNull(list.get(0));
    }

    // -------------------------------------------------------------------------
    //  4.  Utility tests for internal helper methods (via reflection)
    // -------------------------------------------------------------------------

    @Test
    public void testHandleNestedArrayCreatesArrayElementWhenComponentIsArray() throws Exception {
        // The private method handleNestedArray is exercised indirectly via
        // traverseArray – we already have a test for that (testTraverseArrayHandlesNullElementsCorrectly).
        // This test simply ensures that no exception is thrown when a nested array
        // is encountered and the component type itself is an array.
        JsonObject innerArray = new JsonObject();
        innerArray.setItems(new Object[]{1, 2});
        innerArray.setType(int[].class); // mark as an array

        JsonObject outer = new JsonObject();
        outer.setItems(new Object[]{innerArray});
        outer.setTarget(new Object[]{null}); // target array of Object

        // invoke traverseArray which will call handleNestedArray internally
        resolver.callTraverseArray(outer);

        Object[] outerTarget = (Object[]) outer.getTarget();
        assertNotNull(outerTarget[0]);
        assertTrue(outerTarget[0] instanceof int[]);
        int[] inner = (int[]) outerTarget[0];
        assertArrayEquals(new int[]{1, 2}, inner);
    }
}
