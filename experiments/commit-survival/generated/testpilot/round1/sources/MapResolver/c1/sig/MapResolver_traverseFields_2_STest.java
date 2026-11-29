package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.*;

public class MapResolver_traverseFields_2_STest {

    @Test
    public void testTraverseFields() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a MapResolver instance with an empty backing map
        // -----------------------------------------------------------------
        MapResolver resolver = new MapResolver();                     // use the no‑arg ctor
        Field mapField = MapResolver.class.getDeclaredField("map");   // the internal map field
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> backingMap = new HashMap<>();
        mapField.set(resolver, backingMap);                           // inject the empty map

        // -----------------------------------------------------------------
        // Arrange – mock a JsonObject that represents a JSON map with two entries
        // -----------------------------------------------------------------
        JsonObject root = Mockito.mock(JsonObject.class);
        JsonObject entryA = Mockito.mock(JsonObject.class);
        JsonObject entryB = Mockito.mock(JsonObject.class);

        // each entry's name is the map key, its value is the map value
        Mockito.when(entryA.getName()).thenReturn("alpha");
        Mockito.when(entryA.getValue()).thenReturn(123);
        Mockito.when(entryB.getName()).thenReturn("beta");
        Mockito.when(entryB.getValue()).thenReturn("xyz");

        // the root object reports its child fields (the map entries)
        Mockito.when(root.getFields()).thenReturn(Arrays.asList(entryA, entryB));

        // -----------------------------------------------------------------
        // Act – invoke the method under test
        // -----------------------------------------------------------------
        resolver.traverseFields(root);

        // -----------------------------------------------------------------
        // Assert – the backing map now contains the two entries from the JsonObject
        // -----------------------------------------------------------------
        assertThat(backingMap.size(), Matchers.is(2));
        assertThat(backingMap, Matchers.hasEntry("alpha", 123));
        assertThat(backingMap, Matchers.hasEntry("beta", "xyz"));
    }
}
