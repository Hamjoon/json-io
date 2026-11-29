package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ObjectResolver_traverseCollection_4_SBDTest {

    @Test
    public void testTraverseCollection() throws Exception {
        /* -------------------------------------------------
         *  Set‑up a List that will be the collection target
         * ------------------------------------------------- */
        List<Object> targetList = new ArrayList<>();

        /* -------------------------------------------------
         *  Build the JsonObject that represents the JSON
         *  array we want to traverse.
         *
         *  The array contains:
         *   1) a plain String ("hello")
         *   2) a null value
         *   3) a JsonObject that is a reference (id = 1)
         * ------------------------------------------------- */
        JsonObject jsonObj = new JsonObject();
        jsonObj.setTarget(targetList);

        // element that holds a reference
        JsonObject refElement = new JsonObject();
        refElement.setReferenceId(1L);                     // @ref : 1

        // plain string element – must be wrapped in a JsonObject
        JsonObject plainString = new JsonObject();
        plainString.setValue("hello");

        JsonObject[] jsonArray = new JsonObject[]{
                plainString,   // plain String – should be added as‑is
                null,          // null – should be added as‑is
                refElement     // reference – should be resolved to its target
        };
        jsonObj.setJsonArray(jsonArray);

        /* -------------------------------------------------
         *  Prepare the reference map that ObjectResolver will
         *  consult when it encounters a reference id.
         * ------------------------------------------------- */
        JsonObject referencedTarget = new JsonObject();
        referencedTarget.setTarget("refValue");   // the real object the reference points to

        Map<Long, JsonObject> referenceMap = new HashMap<>();
        referenceMap.put(1L, referencedTarget);

        /* -------------------------------------------------
         *  Create the collaborators required by ObjectResolver.
         * ------------------------------------------------- */
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter mockConverter = Mockito.mock(Converter.class);

        // ObjectResolver needs those three arguments in its constructor
        ObjectResolver resolver = Mockito.spy(new ObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter));

        // stub methods that are not the focus of this test
        Mockito.doReturn(null).when(resolver).readWithFactoryIfExists(Mockito.any(), Mockito.isNull());
        Mockito.doNothing().when(resolver).createInstance(Mockito.any(JsonObject.class));
        Mockito.doNothing().when(resolver).push(Mockito.any(JsonObject.class));
        Mockito.doNothing().when(resolver).traverseSpecificType(Mockito.any(JsonObject.class));

        // stub the reference map
        Mockito.doReturn(referenceMap).when(resolver).getReferences();

        // stub ReadOptions – we need only isNonReferenceableClass()
        Mockito.doReturn(false).when(mockReadOptions).isNonReferenceableClass(Mockito.any(Class.class));
        Mockito.doReturn(mockReadOptions).when(resolver).getReadOptions();

        /* -------------------------------------------------
         *  Invoke the protected method via reflection.
         * ------------------------------------------------- */
        Method traverse = ObjectResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, jsonObj);

        /* -------------------------------------------------
         *  Verify the collection now contains the expected
         *  three elements.
         * ------------------------------------------------- */
        assertEquals(3, targetList.size());
        assertEquals("hello", targetList.get(0));
        assertNull(targetList.get(1));
        assertEquals("refValue", targetList.get(2));
    }
}
