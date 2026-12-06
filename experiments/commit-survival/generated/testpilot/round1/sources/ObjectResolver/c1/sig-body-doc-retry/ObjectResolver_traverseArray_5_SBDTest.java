package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ObjectResolver_traverseArray_5_SBDTest {

    @Test
    public void testTraverseArray() throws Exception {
        /* -------------------------------------------------
         *  1.  Build the target array that will receive the values.
         * ------------------------------------------------- */
        Object[] targetArray = new Object[3];               // [null, null, null]

        /* -------------------------------------------------
         *  2.  Build the JsonObject that represents the JSON
         *      array we are deserialising.
         *
         *      The JSON array contains:
         *        0 → null
         *        1 → the literal string "hello"
         *        2 → a reference to an already‑deserialized object
         * ------------------------------------------------- */
        JsonObject jsonArrayObj = new JsonObject();

        // set the underlying Java array that will be filled
        setPrivateField(jsonArrayObj, "target", targetArray);

        // the JSON representation of the array (the @items field)
        Object[] jsonItems = new Object[3];
        jsonItems[0] = null;                     // null element
        jsonItems[1] = "hello";                  // plain string
        JsonObject refElement = new JsonObject(); // element that is a reference
        setPrivateField(refElement, "referenceId", 1L);
        jsonItems[2] = refElement;               // the reference element
        setPrivateField(jsonArrayObj, "jsonArray", jsonItems);

        /* -------------------------------------------------
         *  3.  Prepare the reference map that ObjectResolver
         *      will consult.  The reference id 1L points to a
         *      JsonObject whose target is the String "refTarget".
         * ------------------------------------------------- */
        JsonObject referencedObj = new JsonObject();
        setPrivateField(referencedObj, "target", "refTarget");
        Map<Long, JsonObject> references = new HashMap<>();
        references.put(1L, referencedObj);

        /* -------------------------------------------------
         *  4.  Create a spy of the resolver and stub out the
         *      protected helper methods that are not the
         *      focus of this test.
         * ------------------------------------------------- */
        // --- create mocks for the three constructor arguments -----------------
        // ReadOptions is a package‑private static class inside ObjectResolver.
        // We obtain it via reflection and mock it.
        Class<?> readOptionsClass = Class.forName("com.cedarsoftware.io.ObjectResolver$ReadOptions");
        Object readOptionsMock = Mockito.mock(readOptionsClass);
        // ReferenceTracker and Converter are public classes.
        ReferenceTracker referenceTrackerMock = Mockito.mock(ReferenceTracker.class);
        Converter converterMock = Mockito.mock(Converter.class);

        // --- instantiate ObjectResolver via its constructor --------------------
        ObjectResolver realResolver = (ObjectResolver) ObjectResolver.class
                .getDeclaredConstructor(readOptionsClass, ReferenceTracker.class, Converter.class)
                .newInstance(readOptionsMock, referenceTrackerMock, converterMock);

        // spy so we can stub protected methods
        ObjectResolver resolver = Mockito.spy(realResolver);

        // readWithFactoryIfExists – we do not have any factories in this test
        Mockito.doReturn(null).when(resolver).readWithFactoryIfExists(Mockito.any(), Mockito.any());

        // createInstance – not used for the reference case
        Mockito.doReturn(null).when(resolver).createInstance(Mockito.any());

        // push – we do not need to walk any nested objects
        Mockito.doNothing().when(resolver).push(Mockito.any());

        // getReadOptions – return the mock we created above (it already returns false for any class)
        Mockito.doReturn(readOptionsMock).when(resolver).getReadOptions();

        // getReferences – return the map we built above
        Mockito.doReturn(references).when(resolver).getReferences();

        /* -------------------------------------------------
         *  5.  Invoke the protected method under test via reflection.
         * ------------------------------------------------- */
        Method traverseArray = ObjectResolver.class.getDeclaredMethod("traverseArray", JsonObject.class);
        traverseArray.setAccessible(true);
        traverseArray.invoke(resolver, jsonArrayObj);

        /* -------------------------------------------------
         *  6.  Verify the resulting Java array.
         * ------------------------------------------------- */
        assertNull("Element 0 should be null", targetArray[0]);
        assertEquals("Element 1 should be the literal string", "hello", targetArray[1]);
        assertEquals("Element 2 should be the resolved reference target",
                "refTarget", targetArray[2]);

        /* -------------------------------------------------
         *  7.  Ensure that the JsonObject has been cleared
         *      (its internal collections are nulled) – this
         *      mirrors the final call to jsonObj.clear() in the
         *      implementation.
         * ------------------------------------------------- */
        assertNull(getPrivateField(jsonArrayObj, "jsonArray"));
        assertNull(getPrivateField(jsonArrayObj, "target"));
    }

    /* -----------------------------------------------------------------
     * Helper methods to set / get private fields via reflection.
     * ----------------------------------------------------------------- */
    private static void setPrivateField(Object instance, String fieldName, Object value) throws Exception {
        Field f = instance.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(instance, value);
    }

    private static Object getPrivateField(Object instance, String fieldName) throws Exception {
        Field f = instance.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(instance);
    }
}
