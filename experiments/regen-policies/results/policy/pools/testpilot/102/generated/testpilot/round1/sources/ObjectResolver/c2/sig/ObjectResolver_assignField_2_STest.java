package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ObjectResolver#assignField(JsonObject, Injector, Object)}.
 */
public class ObjectResolver_assignField_2_STest {

    /** Simple POJO used for the test. */
    public static class TestBean {
        // field that will be populated via assignField
        public String myField;
    }

    @Test
    public void testAssignField() {
        // Arrange: create a JsonObject that represents a JSON object with a single property.
        JsonObject json = new JsonObject();
        json.put("myField", "expectedValue");

        // The target object whose field should be set.
        TestBean bean = new TestBean();

        // Injector is not needed for this simple case – pass null.
        Injector injector = null;

        // Act: invoke the method under test.
        new ObjectResolver().assignField(json, injector, bean);

        // Assert: the field on the bean must now contain the value from the JsonObject.
        assertEquals("expectedValue", bean.myField);
    }
}
