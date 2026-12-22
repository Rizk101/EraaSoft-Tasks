# حل تاسكات Lec 5

التاسكات 2 و3 و4 بـ Java، والتاسكات 1 و5 و6 و7 بـ SQL لأنها طالبة جداول.

## Task 1: Constraints (SQL)

```sql
CREATE TABLE Player (
    id   INT NOT NULL UNIQUE,
    name VARCHAR(100) UNIQUE,
    age  INT
);

CREATE TABLE Manger (
    id     INT NOT NULL,
    name   VARCHAR(100),
    salary DECIMAL(10,2),
    UNIQUE (id, name)          -- unique مع بعض
);

-- اسم مختلف لأن Manger اتعمل قبل كدا
CREATE TABLE Manger2 (
    id   INT PRIMARY KEY,      -- NOT NULL + UNIQUE
    name VARCHAR(100),
    age  INT
);
```

## Task 2: Doctor و Patient (Many-to-Many)

كل class فيه `List` من التاني.

```java
// Doctor.java
import java.util.ArrayList;
import java.util.List;

public class Doctor {
    public Long id;
    public String name;
    public double salary;
    public List<Patient> patients = new ArrayList<>();
}

// Patient.java
import java.util.ArrayList;
import java.util.List;

public class Patient {
    public Long id;
    public String name;
    public int age;
    public List<Doctor> doctors = new ArrayList<>();
}
```

## Task 3: Teacher و Language (Many-to-One)

المدرس فيه object واحد من `Language`، واللغة فيها `List` من المدرسين.

```java
// Teacher.java
public class Teacher {
    public Long id;
    public String name;
    public double salary;
    public Language language;
}

// Language.java
import java.util.ArrayList;
import java.util.List;

public class Language {
    public Long id;
    public String name;
    public List<Teacher> teachers = new ArrayList<>();
}
```

## Task 4: Employee و Phone (One-to-One)

كل class فيه object واحد من التاني.

```java
// Employee.java
public class Employee {
    public Long id;
    public String name;
    public int age;
    public Phone phone;
}

// Phone.java
public class Phone {
    public Long id;
    public String phoneNumber;
    public Employee employee;
}
```

## مثال على ربط العلاقات

```java
// Main.java
public class Main {
    public static void main(String[] args) {
        // Many-to-Many
        Doctor d = new Doctor();
        d.name = "Ali";
        Patient p = new Patient();
        p.name = "Omar";
        d.patients.add(p);
        p.doctors.add(d);

        // Many-to-One
        Language lang = new Language();
        lang.name = "Arabic";
        Teacher t = new Teacher();
        t.name = "Sara";
        t.language = lang;
        lang.teachers.add(t);

        // One-to-One
        Employee e = new Employee();
        e.name = "Mona";
        Phone ph = new Phone();
        ph.phoneNumber = "0100000000";
        e.phone = ph;
        ph.employee = e;

        System.out.println(d.patients.get(0).name);
        System.out.println(t.language.name);
        System.out.println(ph.employee.name);
    }
}
```

## Task 5: Doctor و Patient (SQL)

علاقة Many-to-Many محتاجة جدول وسيط.

```sql
CREATE TABLE Doctor (
    id     INT PRIMARY KEY,
    name   VARCHAR(100),
    salary DECIMAL(10,2)
);

CREATE TABLE Patient (
    id   INT PRIMARY KEY,
    name VARCHAR(100),
    age  INT
);

CREATE TABLE Doctor_Patient (
    doctor_id  INT,
    patient_id INT,
    PRIMARY KEY (doctor_id, patient_id),
    FOREIGN KEY (doctor_id)  REFERENCES Doctor(id),
    FOREIGN KEY (patient_id) REFERENCES Patient(id)
);
```

## Task 6: Teacher و Language (SQL)

الـ `FOREIGN KEY` بيتحط في ناحية الـ Many.

```sql
CREATE TABLE Language (
    id   INT PRIMARY KEY,
    name VARCHAR(100)
);

CREATE TABLE Teacher (
    id          INT PRIMARY KEY,
    name        VARCHAR(100),
    salary      DECIMAL(10,2),
    language_id INT,
    FOREIGN KEY (language_id) REFERENCES Language(id)
);
```

## Task 7: Employee و Phone (SQL)

الـ `UNIQUE` على الـ `FOREIGN KEY` هو اللي بيخليها One-to-One.

```sql
CREATE TABLE Phone (
    id          INT PRIMARY KEY,
    phoneNumber VARCHAR(20)
);

CREATE TABLE Employee (
    id       INT PRIMARY KEY,
    name     VARCHAR(100),
    age      INT,
    phone_id INT UNIQUE,
    FOREIGN KEY (phone_id) REFERENCES Phone(id)
);
```
