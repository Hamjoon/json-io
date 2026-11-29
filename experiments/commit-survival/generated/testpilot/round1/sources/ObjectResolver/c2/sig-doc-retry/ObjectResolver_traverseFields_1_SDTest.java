package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

/**
 * Unit test for {@link ObjectResolver#traverseFields(JsonObject)}.
 *
 * The test creates a simple POJO hierarchy, builds a {@code JsonObject}
 * that mirrors the POJO structure and then forces the {@code ObjectResolver}
 * to populate a fresh instance of the POJO using {@code traverseFields}.
 *
 * The test verifies that primitive fields, nested objects and collections
 * are correctly transferred from the JSON representation to the Java object.
 */
public class ObjectResolver_traverseFields_1_SDTest {

    /** Simple POJO used for the test */
    public static class Person {
        public int age;
        public String name;
        public Address address;
        public List<String> tags;
    }

    /** Nested POJO */
    public static class Address {
        public String city;
        public String street;
    }

    @Test
    public void testTraverseFields() throws Exception {
        // ------------------------------------------------------------
        // 1. Prepare the target Java object (empty instance)
        // ------------------------------------------------------------
        Person person = new Person();

        // ------------------------------------------------------------
        // 2. Build a JsonObject that represents the same data
        // ------------------------------------------------------------
        JsonObject json = new JsonObject();
        json.put("age", 30);
        json.put("name", "John");

        JsonObject addressJson = new JsonObject();
        addressJson.put("city", "NY");
        addressJson.put("street", "5th Ave");
        json.put("address", addressJson);

        json.put("tags", Arrays.asList("friend", "colleague"));

        // ------------------------------------------------------------
        // 3. Create an ObjectResolver instance and inject the target
        // ------------------------------------------------------------
        // The current ObjectResolver constructor requires three arguments.
        // We use the default constructors for each of them.
        ObjectResolver resolver = new ObjectResolver(
                new ReadOptions(),
                new ReferenceTracker(),
                new Converter()
        );

        // The ObjectResolver keeps the object it is populating in a private
        // field called "target".  The field name is an implementation detail,
        // therefore we set it via reflection and ignore the case where the
        // field does not exist (the test will still fail later if the field
        // is required).
        try {
            Field targetField = ObjectResolver.class.getDeclaredField("target");
            targetField.setAccessible(true);
            targetField.set(resolver, person);
        } catch (NoSuchFieldException ignored) {
            // If the implementation changes, the test will surface the problem
            // when traverseFields is invoked.
        }

        // Some versions also store the expected type in a field called "type".
        try {
            Field typeField = ObjectResolver.class.getDeclaredField("type");
            typeField.setAccessible(true);
            typeField.set(resolver, Person.class);
        } catch (NoSuchFieldException ignored) {
            // No‑op – not all implementations need this field.
        }

        // ------------------------------------------------------------
        // 4. Invoke the method under test
        // ------------------------------------------------------------
        resolver.traverseFields(json);

        // ------------------------------------------------------------
        // 5. Verify that the POJO has been populated correctly
        // ------------------------------------------------------------
        assertEquals(30, person.age);
        assertEquals("John", person.name);

        assertNotNull("Address should have been instantiated", person.address);
        assertEquals("NY", person.address.city);
        assertEquals("5th Ave", person.address.street);

        assertNotNull("Tags collection should have been set", person.tags);
        assertThat(person.tags, Matchers.contains("friend", "colleague"));
    }
}
