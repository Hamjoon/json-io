package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Map;

import static org.junit.Assert.*;

public class ObjectResolver_traverseCollection_4_SDTest {

    @Test
    public void testTraverseCollection() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a mock Injector that can instantiate any class
        // ------------------------------------------------------------
        Injector injector = Mockito.mock(Injector.class);
        // json‑io's Injector defines newInstance(Class<T>, Object...)
        Mockito.when(injector.newInstance(Mockito.any(Class.class), Mockito.<Object[]>any()))
               .thenAnswer(invocation -> {
                   Class<?> cls = invocation.getArgument(0);
                   return cls.getDeclaredConstructor().newInstance();
               });

        // ------------------------------------------------------------
        // Create the ObjectResolver under test
        // ------------------------------------------------------------
        ReadOptions options = new ReadOptions();
        options.setInjector(injector);
        ReferenceTracker referenceTracker = new ReferenceTracker();
        Converter converter = new Converter(options);
        ObjectResolver resolver = new ObjectResolver(options, referenceTracker, converter);

        // ------------------------------------------------------------
        // Build a JsonObject that represents an ArrayList with two ints
        // ------------------------------------------------------------
        JsonObject json = new JsonObject();
        json.put("$type", "java.util.ArrayList");   // collection class name
        json.put("$id", 1L);                        // object id used by resolver
        json.put("$values", Arrays.asList(10, 20)); // the collection elements

        // ------------------------------------------------------------
        // Invoke the protected traverseCollection method via reflection
        // ------------------------------------------------------------
        Method traverse = ObjectResolver.class.getDeclaredMethod("traverseCollection", JsonObject.class);
        traverse.setAccessible(true);
        traverse.invoke(resolver, json);

        // ------------------------------------------------------------
        // Verify that the resolver stored the created collection correctly
        // ------------------------------------------------------------
        Field objectsField = ObjectResolver.class.getDeclaredField("objects");
        objectsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Long, Object> objects = (Map<Long, Object>) objectsField.get(resolver);

        Object result = objects.get(1L);
        assertNotNull("Resolver should have stored the collection under id 1", result);
        assertTrue("Stored object should be an ArrayList", result instanceof ArrayList);

        @SuppressWarnings("unchecked")
        ArrayList<Integer> list = (ArrayList<Integer>) result;
        assertEquals("Collection should contain the two supplied values in order",
                     Arrays.asList(10, 20), list);
    }
}
