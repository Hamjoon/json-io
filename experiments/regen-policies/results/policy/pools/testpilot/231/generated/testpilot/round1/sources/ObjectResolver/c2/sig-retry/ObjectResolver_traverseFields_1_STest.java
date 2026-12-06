package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ObjectResolver#traverseFields(com.cedarsoftware.io.JsonObject)}.
 */
public class ObjectResolver_traverseFields_1_STest {

    // Simple bean with a variety of fields to be traversed.
    public static class TestBean {
        public int publicField = 42;
        private String privateField = "hidden";
        protected boolean protectedField = true;
        static long staticField = 999L; // should be ignored
    }

    @Test
    public void testTraverseFields() throws Exception {
        // Arrange ------------------------------------------------------------
        TestBean bean = new TestBean();

        // JsonObject is a map‑like holder used by ObjectResolver.
        JsonObject jsonObj = new JsonObject();

        // The ObjectResolver expects the target object to be stored in the
        // private field named "target".  Use reflection to set it.
        Field targetField = JsonObject.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(jsonObj, bean);

        // ObjectResolver requires three constructor arguments.  For this test
        // we can provide simple Mockito mocks because traverseFields only
        // inspects the target object's fields and does not use these collaborators.
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);
        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        // Act ----------------------------------------------------------------
        resolver.traverseFields(jsonObj);

        // Assert -------------------------------------------------------------
        // JsonObject behaves like a Map, so we can query it directly.
        assertEquals("public field value should be written",
                42, jsonObj.get("publicField"));

        assertEquals("private field value should be written",
                "hidden", jsonObj.get("privateField"));

        assertEquals("protected field value should be written",
                true, jsonObj.get("protectedField"));

        // Static fields must not be traversed.
        assertThat("static fields must be ignored",
                jsonObj.keySet(),
                Matchers.not(Matchers.hasItem("staticField")));

        // No extra entries should be present beyond the three instance fields.
        assertEquals("Only three instance fields should be present",
                3, jsonObj.size());
    }
}
