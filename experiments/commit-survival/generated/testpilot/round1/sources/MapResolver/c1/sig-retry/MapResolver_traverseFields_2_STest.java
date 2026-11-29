package com.cedarsoftware.io;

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
        // MapResolver requires three collaborators; we can supply simple mocks.
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        MapResolver resolver = new MapResolver(readOptions, referenceTracker, converter);

        // Replace the internal map with a fresh, empty one so we can inspect it later.
        Field mapField = MapResolver.class.getDeclaredField("map");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Object> backingMap = new HashMap<>();
        mapField.set(resolver, backingMap);

        // -----------------------------------------------------------------
        // Arrange – build a JsonObject that represents a JSON map with two entries
        // -----------------------------------------------------------------
        // In the current version of json‑io, JsonObject exposes its data via public fields
        // (name, value, fields) rather than accessor methods.
        JsonObject entryA = new JsonObject();
        entryA.name = "alpha";
        entryA.value = 123;
        entryA.fields = null;               // leaf node

        JsonObject entryB = new JsonObject();
        entryB.name = "beta";
        entryB.value = "xyz";
        entryB.fields = null;               // leaf node

        JsonObject root = new JsonObject();
        root.name = null;
        root.value = null;
        root.fields = Arrays.asList(entryA, entryB); // the map entries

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
