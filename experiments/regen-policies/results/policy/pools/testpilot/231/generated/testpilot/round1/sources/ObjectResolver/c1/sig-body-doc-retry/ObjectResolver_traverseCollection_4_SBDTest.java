package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ObjectResolver_traverseCollection_4_SBDTest {

    @Test
    public void testTraverseCollection() throws Exception {
        /* -------------------------------------------------
         *  Arrange – build a JsonObject that represents a
         *  collection (ArrayList) containing three elements:
         *   1) a simple Integer (should be added directly)
         *   2) a null value (should be added as null)
         *   3) a JsonObject that is a reference to another
         *      JsonObject whose target is a List<String>.
         * ------------------------------------------------- */

        // 1) target collection
        List<Object> targetList = new ArrayList<>();

        // 2) items that the ObjectResolver will process
        Object[] items = new Object[3];
        items[0] = 42;                     // simple type
        items[1] = null;                   // explicit null
        JsonObject refHolder = new JsonObject(); // will act as a reference holder
        refHolder.setReferenceId(1L);
        items[2] = refHolder;              // reference to another JsonObject

        // 3) the JsonObject that represents the collection itself
        JsonObject collectionJson = new JsonObject();
        collectionJson.setTarget(targetList);
        collectionJson.setItems(items);
        // Use the raw List type – element type defaults to Object
        collectionJson.setType(List.class);

        // -------------------------------------------------
        // Mock the objects that ObjectResolver collaborates with
        // -------------------------------------------------
        // a) Converter – only Integer is a simple type for this test
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.isSimpleTypeConversionSupported(Integer.class)).thenReturn(true);
        // any other class is treated as non‑simple (default false)

        // b) References – resolve reference id 1L to a JsonObject whose target is a List<String>
        JsonObject referencedJson = new JsonObject();
        List<String> referencedTarget = new ArrayList<>();
        referencedTarget.add("referenced");
        referencedJson.setTarget(referencedTarget);

        ObjectResolver.References mockReferences = Mockito.mock(ObjectResolver.References.class);
        Mockito.when(mockReferences.getOrThrow(1L)).thenReturn(referencedJson);

        // c) ReadOptions – for this test we never treat a class as non‑referenceable
        ObjectResolver.ReadOptions mockReadOptions = Mockito.mock(ObjectResolver.ReadOptions.class);
        Mockito.when(mockReadOptions.isNonReferenceableClass(Mockito.any())).thenReturn(false);

        // d) ReferenceTracker – not used directly in this test, but required for the constructor
        ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);

        // -------------------------------------------------
        // Spy on a real ObjectResolver so we can stub protected helpers
        // -------------------------------------------------
        ObjectResolver resolver = Mockito.spy(new ObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter));

        // stub the helper methods that are not the focus of this test
        Mockito.doReturn(mockConverter).when(resolver).getConverter();
        Mockito.doReturn(mockReferences).when(resolver).getReferences();
        Mockito.doReturn(mockReadOptions).when(resolver).getReadOptions();

        // createInstance, push, traverseSpecificType are side‑effects we can ignore
        Mockito.doNothing().when(resolver).createInstance(Mockito.any(JsonObject.class));
        Mockito.doNothing().when(resolver).push(Mockito.any(JsonObject.class));
        Mockito.doNothing().when(resolver).traverseSpecificType(Mockito.any(JsonObject.class));

        // -------------------------------------------------
        // Invoke the protected method via reflection
        // -------------------------------------------------
        Method traverse = ObjectResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, collectionJson);

        // -------------------------------------------------
        // Assert – the target list must contain the three expected elements
        // -------------------------------------------------
        assertEquals("Target list should contain three elements", 3, targetList.size());

        // element 0 – the simple Integer
        assertEquals("First element should be the Integer 42", 42, targetList.get(0));

        // element 1 – the explicit null
        assertNull("Second element should be null", targetList.get(1));

        // element 2 – the resolved reference target (the List<String>)
        assertSame("Third element should be the referenced List<String> instance",
                referencedTarget, targetList.get(2));
    }
}
