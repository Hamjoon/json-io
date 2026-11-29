package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Collections;
import org.mockito.Mockito;

/**
 * Tests the protected {@code traverseArray(JsonObject)} method of {@link ObjectResolver}.
 * The test uses reflection to invoke the method and a Mockito‑spy to stub out the
 * auxiliary protected methods that are not relevant for the exercised code paths.
 */
public class ObjectResolver_traverseArray_5_SBTest {

    @Test
    public void testTraverseArray() throws Exception {
        // -----------------------------------------------------------------
        // Prepare the collaborators required by the ObjectResolver constructor.
        // -----------------------------------------------------------------
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        // Create a spy of ObjectResolver that we can stub protected methods on.
        ObjectResolver resolver = Mockito.spy(new ObjectResolver(readOptions, referenceTracker, converter));

        // -----------------------------------------------------------------
        // Stub out side‑effects that are not relevant for this test.
        // -----------------------------------------------------------------
        // readWithFactoryIfExists – not used in this test, return null.
        Mockito.doReturn(null)
               .when(resolver)
               .readWithFactoryIfExists(Mockito.any(), Mockito.any());

        // createInstance – not used for the simple array elements we test.
        Mockito.doReturn(new Object())
               .when(resolver)
               .createInstance(Mockito.any());

        // push – no stack handling needed for this test.
        Mockito.doNothing()
               .when(resolver)
               .push(Mockito.any());

        // getReferences – return an empty map (no reference handling in this test).
        Mockito.doReturn(Collections.emptyMap())
               .when(resolver)
               .getReferences();

        // getReadOptions – return a mock where isNonReferenceableClass returns false.
        Mockito.when(readOptions.isNonReferenceableClass(Mockito.any()))
               .thenReturn(false);
        Mockito.doReturn(readOptions)
               .when(resolver)
               .getReadOptions();

        // -----------------------------------------------------------------
        // 1) Test empty‑string handling for a non‑String component type.
        //    According to the implementation an empty string should be
        //    converted to {@code null} for any array whose component type
        //    is neither {@code String} nor {@code Object}.
        // -----------------------------------------------------------------
        Integer[] intArray = new Integer[1];
        Object[] intJson = new Object[]{ "" };               // empty string element
        JsonObject intJsonObj = new JsonObject();
        intJsonObj.setTarget(intArray);
        intJsonObj.setJsonArray(intJson);

        // Invoke the protected method via reflection.
        Method traverseArray = ObjectResolver.class
                .getDeclaredMethod("traverseArray", JsonObject.class);
        traverseArray.setAccessible(true);
        traverseArray.invoke(resolver, intJsonObj);

        // The empty string must have been turned into a null entry.
        assertNull("Empty string should become null for Integer[]", intArray[0]);

        // -----------------------------------------------------------------
        // 2) Test normal element assignment for an Object[] array.
        //    The element is a non‑null, non‑empty string and should be stored
        //    unchanged.
        // -----------------------------------------------------------------
        Object[] objArray = new Object[1];
        Object[] objJson = new Object[]{ "hello world" };
        JsonObject objJsonObj = new JsonObject();
        objJsonObj.setTarget(objArray);
        objJsonObj.setJsonArray(objJson);

        traverseArray.invoke(resolver, objJsonObj);

        assertEquals("Element should be stored unchanged",
                "hello world", objArray[0]);
    }
}
