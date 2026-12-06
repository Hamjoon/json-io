package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.*;

public class MapResolver_traverseCollection_4_SDTest {

    @Test
    public void testTraverseCollection() throws Exception {
        // ------------------------------------------------------------
        // 1. Create a MapResolver instance (no‑arg constructor) and
        //    inject the private fields we need.
        // ------------------------------------------------------------
        MapResolver resolver = (MapResolver) MapResolver.class
                .getDeclaredConstructor()
                .newInstance();

        // ------------------------------------------------------------
        // 2. Prepare the collection that the resolver will fill.
        // ------------------------------------------------------------
        List<Object> targetCollection = new ArrayList<>();
        Field collField = MapResolver.class.getDeclaredField("collection");
        collField.setAccessible(true);
        collField.set(resolver, targetCollection);

        // ------------------------------------------------------------
        // 3. Mock the JsonReader that MapResolver uses to deserialize
        //    each element of the JsonObject.
        // ------------------------------------------------------------
        JsonReader mockReader = Mockito.mock(JsonReader.class);
        Field readerField = MapResolver.class.getDeclaredField("jsonReader");
        readerField.setAccessible(true);
        readerField.set(resolver, mockReader);

        // ------------------------------------------------------------
        // 4. Build a JsonObject that represents a collection.
        //    In json‑io a collection is encoded as a JsonObject whose
        //    keys are the array indexes ("0", "1", …) and whose values
        //    are the individual element JsonObjects.
        // ------------------------------------------------------------
        JsonObject jsonArray = new JsonObject();
        JsonObject element0 = new JsonObject(); // could be any object
        JsonObject element1 = new JsonObject();
        jsonArray.put("0", element0);
        jsonArray.put("1", element1);

        // ------------------------------------------------------------
        // 5. Stub the mock JsonReader to return known objects for each
        //    element that will be read.  The current version of
        //    JsonReader#readObject expects a java.lang.reflect.Type
        //    argument, so we stub that method using a generic matcher.
        //    The stub returns the values in the order the method is
        //    invoked, which matches the order of the collection.
        // ------------------------------------------------------------
        Mockito.when(mockReader.readObject(Mockito.any(Type.class)))
               .thenReturn("first", "second");

        // ------------------------------------------------------------
        // 6. Invoke the protected method traverseCollection(JsonObject)
        //    via reflection.
        // ------------------------------------------------------------
        Method traverse = MapResolver.class
                .getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, jsonArray);

        // ------------------------------------------------------------
        // 7. Verify that the collection now contains the deserialized
        //    values in the correct order.
        // ------------------------------------------------------------
        assertThat(targetCollection, contains("first", "second"));

        // ------------------------------------------------------------
        // 8. Verify that JsonReader.readObject was called exactly twice,
        //    once for each element.
        // ------------------------------------------------------------
        Mockito.verify(mockReader, Mockito.times(2))
               .readObject(Mockito.any(Type.class));
        Mockito.verifyNoMoreInteractions(mockReader);
    }
}
