package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ObjectResolver#traverseFields(com.cedarsoftware.io.JsonObject)}.
 *
 * The test builds a small object graph that uses the "$ref" mechanism used by json‑io.
 * It then injects the pre‑created objects into the private {@code objects} map of
 * {@link ObjectResolver} (the map that holds objects indexed by their "$id").
 * After invoking {@code traverseFields} the reference should be replaced by the
 * actual target object.
 */
public class ObjectResolver_traverseFields_1_STest {

    @Test
    public void testTraverseFields() throws Exception {
        // ------------------------------------------------------------
        // 1. Build the JSON‑IO representation of two objects:
        //    - object with $id = 1 (the target of the reference)
        //    - object with $id = 2 that contains a field "friend" that is a $ref to 1
        // ------------------------------------------------------------
        JsonObject target = new JsonObject();
        target.put("$id", 1);
        target.put("name", "Alice");

        JsonObject ref = new JsonObject();
        ref.put("$ref", 1);               // this is the reference that must be resolved

        JsonObject holder = new JsonObject();
        holder.put("$id", 2);
        holder.put("friend", ref);        // field that will be replaced by the real object

        // ------------------------------------------------------------
        // 2. Create an ObjectResolver and inject the pre‑populated objects map.
        //    The resolver expects a private field called "objects" of type Map<Integer,Object>.
        // ------------------------------------------------------------
        // The constructor now requires three arguments: ReadOptions, ReferenceTracker, and Converter.
        // All three have public no‑arg constructors, so we can instantiate them directly.
        ObjectResolver resolver = new ObjectResolver(new ReadOptions(),
                                                     new ReferenceTracker(),
                                                     new Converter());

        // Build the map that the resolver uses internally.
        Map<Integer, Object> objectsMap = new HashMap<>();
        objectsMap.put(1, target);
        objectsMap.put(2, holder);

        // Use reflection to set the private field.
        Field objectsField = ObjectResolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        objectsField.set(resolver, objectsMap);

        // ------------------------------------------------------------
        // 3. Invoke the method under test.
        // ------------------------------------------------------------
        resolver.traverseFields(holder);

        // ------------------------------------------------------------
        // 4. Verify that the "$ref" placeholder has been replaced by the real object.
        // ------------------------------------------------------------
        Object friend = holder.get("friend");
        assertSame("The reference should be resolved to the target object", target, friend);
        // Also verify that the resolved object still contains its original data.
        assertEquals("Alice", ((JsonObject) friend).get("name"));
    }
}
