package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link MetaUtils#newInstance(Converter, Class, Collection)}.
 */
public class MetaUtils_newInstance_8_STest {

    // Simple POJO used for the test
    public static class Person {
        private final String name;
        private final int age;

        public Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        public String getName() { return name; }
        public int getAge() { return age; }
    }

    @Test
    public void testNewInstance() {
        // Arrange – create a mock Converter that simply returns the supplied value
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any(Class.class)))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Arguments that match the Person(String, int) constructor
        List<Object> argumentValues = Arrays.asList("Alice", 30);

        // Act – invoke the method under test
        Object result = MetaUtils.newInstance(mockConverter, Person.class, argumentValues);

        // Assert – verify the created instance is correct
        assertTrue("Result should be an instance of Person", result instanceof Person);
        Person person = (Person) result;
        assertEquals("Alice", person.getName());
        assertEquals(30, person.getAge());
    }
}
