package S3112824.jsonGeneration.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class Role {
    String title;
    String duties;
    float salary;

    public Role(@JsonProperty String title,
                @JsonProperty String duties,
                @JsonProperty float salary) {
        this.title = title;
        this.duties = duties;
        this.salary = salary;
    }

    public String toString() {
        return String.format("Role{title='%s', duties='%s', salary=%f}", title, duties, salary);
    }

    public Role() {}

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDuties() {
        return duties;
    }

    public void setDuties(String duties) {
        this.duties = duties;
    }

    public float getSalary() {
        return salary;
    }

    public void setSalary(float salary) {
        this.salary = salary;
    }
}
