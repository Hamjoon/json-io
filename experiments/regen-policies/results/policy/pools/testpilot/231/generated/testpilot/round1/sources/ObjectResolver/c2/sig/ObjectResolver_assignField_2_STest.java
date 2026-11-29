package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_assignField_2_STest {

    // Simple bean used for the test
    public static class TestBean {
        public String name;
    }

    @Test
    public void testAssignField() {
        // Arrange – create a JsonObject that mimics the JSON representation of the bean
        JsonObject json = new JsonObject();
        json.put("name", "hello world");

        // The target object whose field should be populated
        TestBean bean = new TestBean();

        // Mock the Injector – we only want to verify that it is called correctly
        Injector injector = mock(Injector.class);

        // Act – invoke the method under test
        ObjectResolver.assignField(json, injector, bean);

        // Assert – the injector must have been asked to inject the correct field/value
        verify(injector, times(1)).injectField(bean, "name", "hello world");
        // No other interactions should have occurred
        verifyNoMoreInteractions(injector);
    }
}
