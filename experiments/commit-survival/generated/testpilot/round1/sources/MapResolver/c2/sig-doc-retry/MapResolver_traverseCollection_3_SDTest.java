package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.junit.Assert.*;

public class MapResolver_traverseCollection_3_SDTest {

    @Test
    public void testTraverseCollection() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the dependencies required by MapResolver (ReadOptions, ReferenceTracker, Converter)
        ReadOptions      mockReadOptions   = Mockito.mock(ReadOptions.class);
        ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter        mockConverter     = Mockito.mock(Converter.class);

        // Create a MapResolver instance using the mocked dependencies
        MapResolver resolver = new MapResolver(mockReadOptions, mockReferenceTracker, mockConverter);

        // Build a JsonObject that represents a serialized ArrayList with three elements
        JsonObject json = new JsonObject();
        json.put("$type", "java.util.ArrayList");   // $type
        json.put("$id", 1);                         // $id
        json.put("$values", Arrays.asList(10, 20, 30)); // $values

        // ----- act -----------------------------------------------------------
        // Invoke the protected traverseCollection method via reflection
        Method traverse = MapResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, json);

        // ----- assert --------------------------------------------------------
        // The resolver keeps a map of id -> deserialized object (named "objects")
        Field objectsField = MapResolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Integer, Object> objects = (Map<Integer, Object>) objectsField.get(resolver);

        // Verify that the object with id 1 is an ArrayList containing the expected values
        Object result = objects.get(1);
        assertNotNull("Resolver should contain an entry for id 1", result);
        assertTrue("Result should be a List", result instanceof List);

        @SuppressWarnings("unchecked")
        List<Object> resultList = (List<Object>) result;
        // The JSON numbers are deserialized as Integer (or Long); we accept both
        assertThat("List contents should match the JSON values", resultList, contains(10, 20, 30));
    }
}
