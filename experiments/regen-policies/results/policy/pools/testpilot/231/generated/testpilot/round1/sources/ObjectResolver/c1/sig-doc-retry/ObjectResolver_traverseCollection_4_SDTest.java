package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ObjectResolver_traverseCollection_4_SDTest {

    @Test
    public void testTraverseCollection() throws Exception {
        // ---------- Test with an index‑able collection (ArrayList) ----------
        // Prepare a list with placeholder values (null) – the resolver will replace them.
        List<String> list = new ArrayList<>(Arrays.asList(null, null));

        // Build the JsonObject that represents the collection.
        JsonObject listJson = new JsonObject();
        listJson.setValue(list);                       // the actual collection instance

        JsonObject childA = new JsonObject();
        childA.setValue("first");                      // element that should replace index 0
        JsonObject childB = new JsonObject();
        childB.setValue("second");                     // element that should replace index 1

        // The current JsonObject API does not expose a public setCollectionValues method.
        // Use reflection to set the internal collectionValues field directly.
        Field collectionField = JsonObject.class.getDeclaredField("collectionValues");
        collectionField.setAccessible(true);
        collectionField.set(listJson, Arrays.asList(childA, childB));

        // Construct an ObjectResolver with the required collaborators.
        ObjectResolver resolver = new ObjectResolver(
                new ReadOptions(),
                new ReferenceTracker(),
                new Converter()
        );

        // Invoke the protected method via reflection.
        Method traverse = ObjectResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, listJson);

        // Verify that the list now contains the resolved values in the correct order.
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));

        // ---------- Test with a non‑index‑able collection (HashSet) ----------
        Set<String> set = new HashSet<>();

        JsonObject setJson = new JsonObject();
        setJson.setValue(set);

        JsonObject childC = new JsonObject();
        childC.setValue("alpha");
        JsonObject childD = new JsonObject();
        childD.setValue("beta");

        // Populate the internal collectionValues field for the set JsonObject.
        collectionField.set(setJson, Arrays.asList(childC, childD));

        // Re‑use the same resolver instance.
        traverse.invoke(resolver, setJson);

        // Verify that both elements have been added to the set (order is irrelevant).
        assertThat(set, containsInAnyOrder("alpha", "beta"));
    }
}
