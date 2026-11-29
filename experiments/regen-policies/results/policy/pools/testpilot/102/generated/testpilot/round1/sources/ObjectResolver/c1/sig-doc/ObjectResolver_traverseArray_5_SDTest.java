package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.*;
import java.util.*;

public class ObjectResolver_traverseArray_5_SDTest {

    // Simple holder class with an int[] field that will be populated by ObjectResolver.traverseArray
    public static class Dummy {
        public int[] numbers;
    }

    @Test
    public void testTraverseArray() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare the target object (Dummy) and the reflective Field
        // ------------------------------------------------------------
        Dummy dummy = new Dummy();                     // initially numbers == null
        Field numbersField = Dummy.class.getField("numbers"); // public field

        // ------------------------------------------------------------
        // 2. Build a JsonObject that mimics the JSON representation of an array
        //    The JSON‑IO library stores array elements under the special key "@items"
        // ------------------------------------------------------------
        JsonObject json = new JsonObject();
        // The list may contain raw values (Integer) – ObjectResolver will box/unbox as needed
        json.put("@items", Arrays.asList(10, 20, 30));

        // ------------------------------------------------------------
        // 3. Create an ObjectResolver instance via reflection.
        //    The constructor used by the library is package‑private; we obtain a
        //    no‑arg constructor (also package‑private) and then inject the needed
        //    internal fields (_target, _type, _field) directly.
        // ------------------------------------------------------------
        Class<?> resolverClass = ObjectResolver.class;
        Constructor<?> ctor = resolverClass.getDeclaredConstructor();
        ctor.setAccessible(true);
        ObjectResolver resolver = (ObjectResolver) ctor.newInstance();

        // Inject the internal state that traverseArray relies on
        Field fTarget = resolverClass.getDeclaredField("_target");
        fTarget.setAccessible(true);
        fTarget.set(resolver, dummy);                 // the object that owns the array field

        Field fType = resolverClass.getDeclaredField("_type");
        fType.setAccessible(true);
        fType.set(resolver, int[].class);             // the type of the field we are populating

        Field fField = resolverClass.getDeclaredField("_field");
        fField.setAccessible(true);
        fField.set(resolver, numbersField);           // the reflective Field for Dummy.numbers

        // The ObjectResolver also holds a reference to the JsonReader; it is not used
        // by traverseArray for this simple test, so we leave it null.

        // ------------------------------------------------------------
        // 4. Invoke the protected traverseArray method
        // ------------------------------------------------------------
        Method traverseArray = resolverClass.getDeclaredMethod("traverseArray", JsonObject.class);
        traverseArray.setAccessible(true);
        traverseArray.invoke(resolver, json);

        // ------------------------------------------------------------
        // 5. Verify that the Dummy.numbers array has been created and filled
        // ------------------------------------------------------------
        assertNotNull("The numbers array should have been instantiated", dummy.numbers);
        assertArrayEquals("Array contents should match the JSON @items list",
                new int[]{10, 20, 30}, dummy.numbers);
    }
}
