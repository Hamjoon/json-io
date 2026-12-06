package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.*;

public class ObjectResolver_traverseCollection_4_SBTest {

    @Test
    public void testTraverseCollection() throws Exception {
        // ----- arrange -------------------------------------------------------
        // 1. Create a target collection (ArrayList) that will receive the items.
        List<Object> target = new ArrayList<>();

        // 2. Build a JsonObject that mimics the internal state expected by
        //    ObjectResolver.traverseCollection: it must contain the target collection
        //    and an array of JSON‑compatible items.
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(target);
        Object[] items = new Object[] {
                "string-value",
                Boolean.TRUE,
                Double.valueOf(3.14),
                Long.valueOf(42L),
                null
        };
        jsonObj.setJsonArray(items);

        // 3. Create the collaborators required by ObjectResolver's constructor.
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        // 4. Create a spy of ObjectResolver so we can stub out the protected helper
        //    methods that are not relevant for this test.
        ObjectResolver resolver = Mockito.spy(new ObjectResolver(readOptions, referenceTracker, converter));

        // readWithFactoryIfExists – we want the default path (no factory handling)
        Mockito.doReturn(null)
               .when(resolver)
               .readWithFactoryIfExists(Mockito.any(), Mockito.isNull());

        // createInstance – no real object creation needed for simple values
        Mockito.doReturn(null)
               .when(resolver)
               .createInstance(Mockito.any());

        // push – not needed for this test
        Mockito.doNothing()
               .when(resolver)
               .push(Mockito.any());

        // getReferences – there are no @ref entries in our test data
        Mockito.doReturn(Collections.emptyMap())
               .when(resolver)
               .getReferences();

        // getReadOptions – we need a stub that reports no class as non‑referenceable
        Mockito.when(readOptions.isNonReferenceableClass(Mockito.any()))
               .thenReturn(false);
        Mockito.doReturn(readOptions)
               .when(resolver)
               .getReadOptions();

        // ----- act -----------------------------------------------------------
        // The method under test is protected, so we invoke it via reflection.
        Method traverse = ObjectResolver.class
                .getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, jsonObj);

        // ----- assert ---------------------------------------------------------
        // 1. The target collection must contain the same elements (preserving order)
        assertEquals("Collection size mismatch", items.length, target.size());
        assertThat(target, Matchers.contains(
                "string-value",
                true,
                3.14,
                42L,
                null
        ));

        // 2. After traversal the JsonObject should be cleared (its internal array null)
        //    The clear() implementation nulls the jsonArray; we verify that.
        assertNull("JsonObject should have cleared its jsonArray", jsonObj.getJsonArray());
    }
}
