package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.io.ByteArrayInputStream;

import static org.junit.Assert.*;

public class ConvertableFactoryTest {

    /**
     * Helper method to obtain a concrete {@link Resolver} instance.
     * The {@link JsonReader} creates the concrete resolver implementation used by the library.
     */
    private Resolver getResolver() {
        // an empty JSON object is sufficient – the resolver will be created but never used for real conversion
        JsonReader reader = new JsonReader(
                new ByteArrayInputStream("{}".getBytes()),
                new ReadOptions()
        );
        return reader.getResolver();
    }

    @Test
    public void testGetType() {
        ConvertableFactory<String> factory = new ConvertableFactory<>(String.class);
        assertEquals(String.class, factory.getType());
    }

    @Test
    public void testIsObjectFinal() {
        ConvertableFactory<Integer> factory = new ConvertableFactory<>(Integer.class);
        assertTrue(factory.isObjectFinal());
    }

    @Test
    public void testNewInstance_WithSimpleValue() {
        // Arrange – a JsonObject that holds a raw value (no map entries)
        JsonObject json = new JsonObject();
        String expected = "hello world";
        json.setValue(expected);               // now json.hasValue() == true

        Resolver resolver = getResolver();

        // Act
        ConvertableFactory<String> factory = new ConvertableFactory<>(String.class);
        Object result = factory.newInstance(null, json, resolver);

        // Assert – the factory should return the raw value unchanged
        assertEquals(expected, result);
        // The JsonObject should have been marked as finished (setFinishedTarget returns the target)
        assertSame(expected, json.setFinishedTarget(result, true));
    }

    @Test
    public void testNewInstance_WithNoValueAndNoReferences() {
        // Arrange – a JsonObject that acts as a map but contains no special reference entries
        JsonObject parent = new JsonObject();
        JsonObject child = new JsonObject();
        child.setValue("child value");
        parent.put("childKey", child);          // parent.hasValue() == false, entry is a normal JsonObject

        Resolver resolver = getResolver();

        // Act – use Object.class as the target type; the built‑in converter will simply return the JsonObject itself
        ConvertableFactory<Object> factory = new ConvertableFactory<>(Object.class);
        Object result = factory.newInstance(null, parent, resolver);

        // Assert – the returned object should be the original JsonObject (no conversion performed)
        assertSame(parent, result);
        // The map entry should still point to the original child JsonObject (no reference resolution took place)
        assertSame(child, parent.get("childKey"));
    }

    @Test
    public void testResolveReferences_DoesNotAlterNonReferenceEntries() {
        // Arrange – a parent JsonObject containing a child JsonObject that is NOT a reference
        JsonObject parent = new JsonObject();
        JsonObject child = new JsonObject();
        child.setValue("I am not a reference");
        parent.put("someKey", child);

        Resolver resolver = getResolver();

        // Act – invoke newInstance; the resolveReferences method will iterate over the entry but leave it untouched
        ConvertableFactory<Object> factory = new ConvertableFactory<>(Object.class);
        Object result = factory.newInstance(null, parent, resolver);

        // Assert – the child entry must remain unchanged
        assertSame(child, parent.get("someKey"));
        // The factory must still return the original JsonObject (as per the Object.class conversion rule)
        assertSame(parent, result);
    }
}
