package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ObjectResolver_traverseFields_1_SBDTest {

    // Simple POJO used for the test
    public static class Person {
        public int age;
    }

    // Minimal Injector implementation that sets a field via reflection
    public static class SimpleInjector extends Injector {
        private final Field field;

        public SimpleInjector(Field field) {
            this.field = field;
        }

        @Override
        public void inject(Object target, Object value) {
            try {
                field.setAccessible(true);
                field.set(target, value);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
    }

    // Subclass of ObjectResolver that returns a mocked ReadOptions instance
    private static class TestObjectResolver extends ObjectResolver {
        private final ReadOptions readOptions;

        TestObjectResolver(ReadOptions readOptions,
                           ReferenceTracker referenceTracker,
                           Converter converter) {
            super(readOptions, referenceTracker, converter);
            this.readOptions = readOptions;
        }

        @Override
        public ReadOptions getReadOptions() {
            return readOptions;
        }
    }

    @Test
    public void testTraverseFields() throws Exception {
        // Arrange ------------------------------------------------------------
        Person person = new Person();          // target object, age = 0
        Field ageField = Person.class.getField("age");
        Injector ageInjector = new SimpleInjector(ageField);

        // Build the injector map that ObjectResolver will query
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("age", ageInjector);

        // Mock ReadOptions to return our injector map and no missing‑field handler
        ReadOptions mockReadOptions = mock(ReadOptions.class);
        when(mockReadOptions.getDeepInjectorMap(Person.class)).thenReturn(injectorMap);
        when(mockReadOptions.getMissingFieldHandler()).thenReturn(null);

        // Mock the other collaborators required by ObjectResolver
        ReferenceTracker mockReferenceTracker = mock(ReferenceTracker.class);
        Converter mockConverter = mock(Converter.class);

        // Create a JsonObject mock that supplies the JSON data and the target
        JsonObject mockJson = mock(JsonObject.class);
        Map<String, Object> jsonData = new HashMap<>();
        jsonData.put("age", 25);               // JSON says age = 25

        when(mockJson.isFinished()).thenReturn(false);
        // entrySet() in JsonObject returns Set<Map.Entry<Object,Object>> in the library,
        // so we need an unchecked cast here.
        @SuppressWarnings("unchecked")
        Set<Map.Entry<Object, Object>> entrySet = (Set) jsonData.entrySet();
        when(mockJson.entrySet()).thenReturn(entrySet);
        when(mockJson.getTarget()).thenReturn(person);
        // setFinished is void – just verify it gets called
        doNothing().when(mockJson).setFinished();

        // Use the test‑specific resolver
        ObjectResolver resolver = new TestObjectResolver(mockReadOptions,
                                                         mockReferenceTracker,
                                                         mockConverter);

        // Act ----------------------------------------------------------------
        resolver.traverseFields(mockJson);

        // Assert -------------------------------------------------------------
        assertEquals("The age field should be set from the JSON value", 25, person.age);
        verify(mockJson).setFinished();        // ensure the JsonObject is marked finished
    }
}
