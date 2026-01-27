package S3112824.jsonGeneration;

import S3112824.jsonGeneration.model.Person;
import S3112824.jsonGeneration.model.Role;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import static S3112824.jsonGeneration.RandomModelDataGenerator.intNumbers.TEN_MILLION;
import static S3112824.jsonGeneration.RandomModelDataGenerator.intNumbers.TEN_THOUSAND;

public class RandomModelDataGenerator {

    private static final Random random = new Random();

    public enum intNumbers {
        MAX_INTEGER_LIMIT(2147483647),
        MIN_INTEGER_LIMIT(-2147483648),
        TEN_MILLION(10000000),
        ONE_MILLION(1000000),
        TWO_HUNDRED_THOUSAND(200000),
        FIFTY_THOUSAND(50000),
        TEN_THOUSAND(10000),
        ONE_HUNDRED_THOUSAND(100000);

        public final int value;

        intNumbers(int value) {
            this.value = value;
        }
    }

    public static void main(String[] args) {
        RandomModelDataGenerator generator = new RandomModelDataGenerator();
        List<Person> personList = generator.generatePersons(intNumbers.ONE_HUNDRED_THOUSAND.value);

        try {
            generator.writeJSONDataToFile(personList);
        }
        catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public RandomModelDataGenerator() {}

    private void writeJSONDataToFile(List<Person> personList) throws IOException {
        ObjectMapper mapper = new ObjectMapper();

        Path path = Paths.get("shared-data","json", "output.json");

        if (!Files.exists(path)) {
            Files.createFile(path);
        }
        mapper.writeValue(new File(path.toUri()), personList);
    }

    public Random getRandom() {
        return random;
    }

    public int getRandomIndexFromData(int sizeOfDataset) {
        return random.nextInt(sizeOfDataset);
    }


    public List<Person> generatePersons(int numberOfPersons) {
        System.out.println("Generating persons...");
        List<Person> persons = new ArrayList<>();

        for (int i = 0; i < numberOfPersons; i++) {
            persons.add(generatePerson());
        }

        System.out.println("Generated " + persons.size() + " persons.");
        return persons;
    }

    public Role generateRole() {
        String title = randomString(10);
        String duties = randomString(10);
        float salary = random.nextInt(TEN_MILLION.value);
        return new Role(title, duties, salary);
    }

    public Person generatePerson() {
        String name = randomString(20);
        String email = randomString(20) + "@gmail.com";
        int age = random.nextInt(TEN_THOUSAND.value);
        String favouriteFood = randomString(30);
        String hairColour = randomString(20);
        String eyeColour = randomString(20);
        String nationality = randomString(20);
        String company = randomString(20);
        List<String> skills = generateSkills(random.nextInt(30));

        Role role = generateRole();
        UUID uuid = UUID.randomUUID();

        BigDecimal salary = BigDecimal.valueOf(random.nextInt(1000000));

        return new Person(name, age, email, company, skills, favouriteFood, role, uuid, salary, hairColour, eyeColour, nationality);
    }

    public List<String> generateSkills(int numberOfSkills) {
        List<String> skills = new ArrayList<>();
        for (int i = 0; i < numberOfSkills; i++) {
            skills.add(randomString(10));
        }
        return skills;
    }

    public char randomLetter() {
        return chars[random.nextInt(26)];
    }


    private String randomString(int length) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < length; i++) {
            sb.append(randomLetter());
        }

        return sb.toString();
    }


    private static final char[] chars = new char[26];

    static {
        chars[0] = 'a';
        chars[1] = 'b';
        chars[2] = 'c';
        chars[3] = 'd';
        chars[4] = 'e';
        chars[5] = 'f';
        chars[6] = 'g';
        chars[7] = 'h';
        chars[8] = 'i';
        chars[9] = 'j';
        chars[10] = 'k';
        chars[11] = 'l';
        chars[12] = 'm';
        chars[13] = 'n';
        chars[14] = 'o';
        chars[15] = 'p';
        chars[16] = 'q';
        chars[17] = 'r';
        chars[18] = 's';
        chars[19] = 't';
        chars[20] = 'u';
        chars[21] = 'v';
        chars[22] = 'w';
        chars[23] = 'x';
        chars[24] = 'y';
        chars[25] = 'z';
    }
}
