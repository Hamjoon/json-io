package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIo;
import com.cedarsoftware.io.options.ReadOptions;
import com.cedarsoftware.io.options.WriteOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class JsonIo_deepCopy_7_SBTest {

    // Simple POJO hierarchy for testing deep copy
    public static class Address {
        private String city;
        private String street;

        public Address() { }

        public Address(String city, String street) {
            this.city = city;
            this.street = street;
        }

        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }

        public String getStreet() { return street; }
        public void setStreet(String street) { this.street = street; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Address)) return false;
            Address address = (Address) o;
            return (city == null ? address.city == null : city.equals(address.city)) &&
                   (street == null ? address.street == null : street.equals(address.street));
        }

        @Override
        public int hashCode() {
            int result = city != null ? city.hashCode() : 0;
            result = 31 * result + (street != null ? street.hashCode() : 0);
            return result;
        }
    }

    public static class Person {
        private String name;
        private Address address;

        public Person() { }

        public Person(String name, Address address) {
            this.name = name;
            this.address = address;
        }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public Address getAddress() { return address; }
        public void setAddress(Address address) { this.address = address; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Person)) return false;
            Person person = (Person) o;
            return (name == null ? person.name == null : name.equals(person.name)) &&
                   (address == null ? person.address == null : address.equals(person.address));
        }

        @Override
        public int hashCode() {
            int result = name != null ? name.hashCode() : 0;
            result = 31 * result + (address != null ? address.hashCode() : 0);
            return result;
        }
    }

    @Test
    public void testDeepCopy() {
        // Arrange: create a Person with nested Address
        Address originalAddress = new Address("Springfield", "742 Evergreen Terrace");
        Person originalPerson = new Person("Homer Simpson", originalAddress);

        // Act: deep copy using JsonIo (null options trigger defaults)
        Person copiedPerson = JsonIo.deepCopy(originalPerson, (ReadOptions) null, (WriteOptions) null);

        // Assert: copy is a different instance but equal in content
        assertNotSame("The copied object should be a different instance", originalPerson, copiedPerson);
        assertEquals("The copied object should be equal to the original", originalPerson, copiedPerson);
        assertNotSame("Nested address should also be a different instance",
                originalPerson.getAddress(), copiedPerson.getAddress());

        // Mutate the original and verify the copy does not change (deep copy verification)
        originalPerson.getAddress().setCity("Shelbyville");
        originalPerson.setName("Marge Simpson");

        assertEquals("Copy's name should remain unchanged after original mutation",
                "Homer Simpson", copiedPerson.getName());
        assertEquals("Copy's address city should remain unchanged after original mutation",
                "Springfield", copiedPerson.getAddress().getCity());
    }
}
