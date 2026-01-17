package S3112824.jsonGeneration.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class Person {

    String name;
    int age;
    String email;
    String company;
    List<String> skills;
    String favouriteFood;
    String hairColour;
    String eyeColour;
    String nationality;

    Role role;

    // more intensive data types to parse.
    UUID id;
    BigDecimal salary;

    public Person(@JsonProperty String name,
                  @JsonProperty int age,
                  @JsonProperty String email,
                  @JsonProperty String company,
                  @JsonProperty List<String> skills,
                  @JsonProperty String favouriteFood,
                  @JsonProperty Role role, UUID id,
                  @JsonProperty BigDecimal salary,
                  @JsonProperty String hairColour,
                  @JsonProperty String eyeColour,
                  @JsonProperty String nationality) {
        this.name = name;
        this.age = age;
        this.email = email;
        this.company = company;
        this.skills = skills;
        this.favouriteFood = favouriteFood;
        this.role = role;
        this.id = id;
        this.salary = salary;
        this.hairColour = hairColour;
        this.eyeColour = eyeColour;
        this.nationality = nationality;
    }

    public String toString() {
        return String.format("Person{name='%s', age=%d, email='%s', role=%s}", name, age, email, role);
    }


    public Person() {}

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public List<String> getSkills() {
        return skills;
    }

    public void setSkills(List<String> skills) {
        this.skills = skills;
    }

    public String getFavouriteFood() {
        return favouriteFood;
    }

    public void setFavouriteFood(String favouriteFood) {
        this.favouriteFood = favouriteFood;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
