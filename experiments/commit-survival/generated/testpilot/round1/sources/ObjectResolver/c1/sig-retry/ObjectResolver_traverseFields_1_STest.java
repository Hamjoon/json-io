package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Map;

/**
 * Unit test for {@link ObjectResolver#traverseFields(JsonObject)}.
 *
 * The test creates a simple POJO, wraps it in a {@link JsonObject},
 * populates the JsonObject with field values and then invokes
 * {@code traverseFields}.  After the call the POJO's fields must contain
 * the values supplied in the JsonObject while static and transient
 * fields remain untouched.
 */
public class ObjectResolver_traverseFields_1_STest {

    /** Simple bean used for the test. */
    public static class TestBean {
        public int a;                     // public field
        private String b;                // private field
        public static int staticField;   // static field – should be ignored
        public transient int transientField; // transient – should be ignored

        public String getB() {
            return b;
        }
    }

    @Test
    public void testTraverseFields() {
        // Arrange – create the bean and the JsonObject that represents it
        TestBean bean = new TestBean();

        JsonObject json = new JsonObject();
        json.setTarget(bean);                 // the object that will receive the values
        json.put("a", 123);                   // public field
        json.put("b", "test-value");         // private field
        json.put("staticField", 999);         // static field – should be ignored
        json.put("transientField", 555);      // transient field – should be ignored

        // Act – invoke the method under test
        // ObjectResolver requires three collaborators; we can supply default instances.
        ReadOptions readOptions = new ReadOptions();
        ReferenceTracker referenceTracker = new ReferenceTracker();
        Converter converter = new Converter();

        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);
        resolver.traverseFields(json);

        // Assert – public and private fields are populated,
        // static and transient fields remain at their default values
        assertEquals("Public field 'a' should be set", 123, bean.a);
        assertEquals("Private field 'b' should be set via reflection", "test-value", bean.getB());

        // static field is a class variable – it should not be altered by traverseFields
        assertEquals("Static field must remain at its default (0)", 0, TestBean.staticField);

        // transient field must also be untouched
        assertEquals("Transient field must remain at its default (0)", 0, bean.transientField);
    }
}
