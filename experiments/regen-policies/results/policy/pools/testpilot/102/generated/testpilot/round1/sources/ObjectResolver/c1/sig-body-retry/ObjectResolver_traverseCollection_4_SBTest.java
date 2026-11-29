package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ObjectResolver_traverseCollection_4_SBTest {

    @Test
    public void testTraverseCollection() throws Exception {
        /* -------------------------------------------------
         *  Set up the collaborators required by ObjectResolver.
         * ------------------------------------------------- */
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simple‑type conversion is always supported for the test data.
        Mockito.when(mockConverter.isSimpleTypeConversionSupported(
                Mockito.any(Class.class), Mockito.any(Class.class)))
                .thenReturn(true);

        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        // Treat every class as reference‑able.
        Mockito.when(mockReadOptions.isNonReferenceableClass(Mockito.any(Class.class)))
                .thenReturn(false);

        ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);

        // ObjectResolver is a concrete class – we can instantiate it directly.
        ObjectResolver resolver = new ObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter);

        /* -------------------------------------------------
         *  1️⃣  Simple collection – not finished, contains
         *      integers and a null.
         * ------------------------------------------------- */
        List<Integer> list = new ArrayList<>();
        JsonObject json = new JsonObject();
        json.setTarget(list);
        json.setItems(new Object[]{1, 2, null, 3});
        json.setType(java.util.List.class); // raw type – element type defaults to Object

        // invoke the protected method via reflection
        Method traverse = ObjectResolver.class
                .getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, json);

        // verify that the list now holds the same elements (null is preserved)
        assertEquals(4, list.size());
        assertEquals(Integer.valueOf(1), list.get(0));
        assertEquals(Integer.valueOf(2), list.get(1));
        assertNull(list.get(2));
        assertEquals(Integer.valueOf(3), list.get(3));

        /* -------------------------------------------------
         *  2️⃣  Collection that is already marked as finished.
         *      The method must return immediately and leave the
         *      target collection untouched.
         * ------------------------------------------------- */
        List<Integer> list2 = new ArrayList<>();
        JsonObject json2 = new JsonObject();
        json2.setTarget(list2);
        json2.setItems(new Object[]{5});
        json2.setType(java.util.List.class);

        // force the internal 'finished' flag to true (field name differs between versions)
        Field finishedFlag;
        try {
            finishedFlag = JsonObject.class.getDeclaredField("finished");
        } catch (NoSuchFieldException e) {
            // fallback to the name used in older versions
            finishedFlag = JsonObject.class.getDeclaredField("isFinished");
        }
        finishedFlag.setAccessible(true);
        finishedFlag.setBoolean(json2, true);

        // invoke again – nothing should be added to list2
        traverse.invoke(resolver, json2);
        assertTrue("List must remain empty when JsonObject is already finished", list2.isEmpty());
    }
}
