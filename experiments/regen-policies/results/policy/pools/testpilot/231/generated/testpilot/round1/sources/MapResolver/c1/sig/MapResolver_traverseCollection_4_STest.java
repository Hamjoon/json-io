package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Method;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class MapResolver_traverseCollection_4_STest {

    @Test
    public void testTraverseCollection() throws Exception {
        // ----- arrange -------------------------------------------------------
        // target collection that the resolver will populate
        List<String> target = new ArrayList<>();

        // mock JsonReader – required by MapResolver constructor
        JsonReader mockReader = mock(JsonReader.class);

        // create the resolver with the target collection
        MapResolver resolver = new MapResolver(target, List.class, mockReader);

        // mock JsonObject that represents a JSON array with two elements
        JsonObject mockJson = mock(JsonObject.class);
        when(mockJson.size()).thenReturn(2);
        when(mockJson.get(0)).thenReturn("first");
        when(mockJson.get(1)).thenReturn("second");
        // traverseCollection may call getReader(); provide the same mock
        when(mockJson.getReader()).thenReturn(mockReader);

        // ----- act -----------------------------------------------------------
        // invoke the protected method via reflection
        Method traverse = MapResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, mockJson);

        // ----- assert --------------------------------------------------------
        // the target collection should now contain the values from the JsonObject
        assertEquals(2, target.size());
        assertEquals("first", target.get(0));
        assertEquals("second", target.get(1));

        // verify that JsonObject was queried as expected
        verify(mockJson, times(1)).size();
        verify(mockJson, times(1)).get(0);
        verify(mockJson, times(1)).get(1);
    }
}
