package S3112824;

import S3112824.jsonGeneration.RandomModelDataGenerator;
import S3112824.jsonGeneration.model.Person;
import org.apache.commons.collections4.OrderedMap;
import org.apache.commons.collections4.map.LinkedMap;
import org.apache.commons.collections4.map.UnmodifiableOrderedMap;
import org.apache.commons.collections4.map.alternativepattern.UnmodifiableOrderedMapNoDecorator;
import org.apache.commons.collections4.map.alternativepattern.UnmodifiableOrderedMapNoDecoratorLinkedHashMap;
import org.apache.commons.collections4.map.alternativepattern.UnmodifiableOrderedMapNoDecoratorWithDoublyLinkedMap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

public class TestingCommonsOperationEquality {

    private static List<Person> personsList;
    private static OrderedMap<Integer, Person> orderedMap;

    // the maps to be tested
    private static UnmodifiableOrderedMap<Integer, Person> unmodifiableOrderedMap;
    private static UnmodifiableOrderedMapNoDecorator<Integer, Person> unmodifiableOrderedMapNoDecorator;
    private static UnmodifiableOrderedMapNoDecoratorWithDoublyLinkedMap<Integer, Person> unmodifiableOrderedMapNoDecoratorWithDoublyLinkedMap;

    @BeforeAll
    public static void setup() throws Exception {
        RandomModelDataGenerator generator = new RandomModelDataGenerator();

        // List of X size
        personsList =  generator.generatePersons();
        LinkedMap<Integer, Person> tempLinkedMap = new LinkedMap<>();


        for (int i = 0; i < personsList.size(); i++) {
            tempLinkedMap.put(i, personsList.get(i));
        }

        // pre-requisites
        unmodifiableOrderedMap = (UnmodifiableOrderedMap<Integer, Person>) UnmodifiableOrderedMap.unmodifiableOrderedMap(tempLinkedMap);
        unmodifiableOrderedMapNoDecoratorWithDoublyLinkedMap = (UnmodifiableOrderedMapNoDecoratorWithDoublyLinkedMap<Integer, Person>) UnmodifiableOrderedMapNoDecoratorWithDoublyLinkedMap.unmodifiableOrderedMapNoDecorator(tempLinkedMap);
        unmodifiableOrderedMapNoDecorator = (UnmodifiableOrderedMapNoDecorator<Integer, Person>) UnmodifiableOrderedMapNoDecorator.unmodifiableOrderedMapNoDecorator(tempLinkedMap);
    }

    @Test
    public void verifyFirstAndLastElementInMap() {

        // expectations
        Person firstElement = personsList.getFirst();
        Person lastElement = personsList.getLast();

        // actual values for decorated implementation
        Person decoratedValueAssociatedWithFirstKey = unmodifiableOrderedMap.get(0);
        Person decoratedValueAssociatedWithLastKey = unmodifiableOrderedMap.get(personsList.size() - 1);

        Person undecoratedValueAssociatedWithFirstKey = unmodifiableOrderedMapNoDecorator.get(0);
        Person undecoratedValueAssociatedWithLastKey = unmodifiableOrderedMapNoDecorator.get(personsList.size() - 1);

        Assertions.assertEquals(lastElement, decoratedValueAssociatedWithLastKey);
        Assertions.assertEquals(firstElement, decoratedValueAssociatedWithFirstKey);

        Assertions.assertEquals(lastElement, undecoratedValueAssociatedWithLastKey);
        Assertions.assertEquals(firstElement, undecoratedValueAssociatedWithFirstKey);
    }

    @Test
    public void verifyMapSize() {
        Assertions.assertEquals(personsList.size(), unmodifiableOrderedMap.size());
        Assertions.assertEquals(personsList.size(), unmodifiableOrderedMapNoDecorator.size());
    }

    @Test
    public void checkIndexingIntoMap() {
        Person currentElement = personsList.get(4);

        final int elementToIndex = 5;

        Integer decoratedPreviousKey = unmodifiableOrderedMap.previousKey(elementToIndex);
        Integer undecoratedPreviousKey = unmodifiableOrderedMapNoDecorator.previousKey(elementToIndex);
        Integer undecoratedNewImplementationPreviousKey = unmodifiableOrderedMapNoDecoratorWithDoublyLinkedMap.previousKey(elementToIndex);

        Assertions.assertEquals(decoratedPreviousKey, undecoratedPreviousKey);
        //Assertions.assertEquals(currentElement, unmodifiableOrderedMap.get(decoratedPreviousKey));
        Assertions.assertEquals(currentElement, unmodifiableOrderedMapNoDecoratorWithDoublyLinkedMap.get(undecoratedNewImplementationPreviousKey));
    }
}
