import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// Oracle + JDBC (محتاج ojdbc jar في المشروع)
// شغّله على schema تجريبي فاضي
public class ConstraintsTasks {

    static final String URL = "jdbc:oracle:thin:@localhost:1521/XEPDB1";
    static final String USER = "your_user";
    static final String PASS = "your_password";

    static Statement st;

    // بينفذ الأمر ويطبع النتيجة، ولو فشل يكمّل على اللي بعده
    static void run(String sql) {
        try {
            st.execute(sql);
            System.out.println("OK    : " + sql);
        } catch (SQLException e) {
            System.out.println("ERROR : " + sql + " -> " + e.getMessage());
        }
    }

    public static void main(String[] args) throws SQLException {
        try (Connection con = DriverManager.getConnection(URL, USER, PASS);
             Statement s = con.createStatement()) {
            st = s;
            setup();
            check();
            add();
            drop();
            rename();
            disable();
            enable();
        }
    }

    // جداول أساسية التاسكات بتفترض إنها موجودة
    static void setup() {
        run("CREATE TABLE Departments (dept_id NUMBER)");
        run("CREATE TABLE Customers (id NUMBER PRIMARY KEY, email VARCHAR2(100))");
        run("CREATE TABLE Users (id NUMBER CONSTRAINT pk_users PRIMARY KEY, username VARCHAR2(50), "
                + "email VARCHAR2(100) CONSTRAINT uq_email UNIQUE)");
        run("CREATE TABLE Orders (id NUMBER, customer_id NUMBER)");
        run("CREATE TABLE Accounts (id NUMBER, balance NUMBER)");
        run("CREATE TABLE Products (id NUMBER CONSTRAINT pk_products PRIMARY KEY, price NUMBER)");
        run("CREATE TABLE Contacts (id NUMBER, phone VARCHAR2(20) NOT NULL)");
    }

    // 1. CHECK Constraint
    static void check() {
        run("CREATE TABLE Employees (id NUMBER, dept_id NUMBER, salary NUMBER, "
                + "age NUMBER CONSTRAINT chk_emp_age CHECK (age >= 18), "
                + "CONSTRAINT chk_salary CHECK (salary > 0))");
        run("CREATE TABLE Staff (id NUMBER, salary NUMBER "
                + "CONSTRAINT chk_staff_salary CHECK (salary BETWEEN 3000 AND 10000))");
        run("ALTER TABLE Products ADD CONSTRAINT chk_price CHECK (price > 0)");
        run("CREATE TABLE Students (id NUMBER, "
                + "age NUMBER CONSTRAINT chk_age CHECK (age >= 18), "
                + "grade CHAR(1) CONSTRAINT chk_grade CHECK (grade IN ('A','B','C','D','E','F')))");
    }

    // 2. Adding Constraints via ALTER TABLE
    static void add() {
        run("ALTER TABLE Customers MODIFY email NOT NULL");
        run("ALTER TABLE Users ADD CONSTRAINT uq_username UNIQUE (username)");
        run("ALTER TABLE Orders ADD CONSTRAINT fk_order_customer "
                + "FOREIGN KEY (customer_id) REFERENCES Customers(id)");
        run("ALTER TABLE Accounts ADD CONSTRAINT chk_balance CHECK (balance >= 0)");
        run("ALTER TABLE Departments ADD CONSTRAINT pk_departments PRIMARY KEY (dept_id)");
    }

    // 3. Dropping Constraints
    static void drop() {
        run("ALTER TABLE Employees DROP CONSTRAINT chk_salary");
        run("ALTER TABLE Users DROP CONSTRAINT uq_email");
        run("ALTER TABLE Products DROP PRIMARY KEY");
        run("ALTER TABLE Orders DROP CONSTRAINT fk_order_customer");
        run("ALTER TABLE Contacts MODIFY phone NULL");
    }

    // 4. Renaming Constraints
    static void rename() {
        run("ALTER TABLE Students RENAME CONSTRAINT chk_age TO check_min_age");

        run("ALTER TABLE Employees ADD CONSTRAINT fk_emp_dept "
                + "FOREIGN KEY (dept_id) REFERENCES Departments(dept_id)");
        run("ALTER TABLE Employees RENAME CONSTRAINT fk_emp_dept TO fk_employee_department");

        run("ALTER TABLE Users RENAME CONSTRAINT pk_users TO pk_users_id");
        run("ALTER TABLE Users RENAME CONSTRAINT uq_username TO uk_user_name");

        // الفرق في الـ syntax (للعرض بس، مش بيتنفذ على Oracle)
        System.out.println("SQL Server : EXEC sp_rename 'dbo.old_name', 'new_name', 'OBJECT';");
        System.out.println("PostgreSQL : ALTER TABLE t RENAME CONSTRAINT old_name TO new_name;");
    }

    // 5. Disabling Constraints
    static void disable() {
        run("ALTER TABLE Orders ADD CONSTRAINT fk_customer_order "
                + "FOREIGN KEY (customer_id) REFERENCES Customers(id)");
        run("ALTER TABLE Orders DISABLE CONSTRAINT fk_customer_order");
        disableAll("PRODUCTS");
        run("ALTER TABLE Accounts DISABLE CONSTRAINT chk_balance");
        // CASCADE بيعطّل كمان الـ FKs اللي بتشاور عليه
        run("ALTER TABLE Departments DISABLE PRIMARY KEY CASCADE");
        // قبل الـ bulk insert: استخدم disableAll("TABLE_NAME")
    }

    // 6. Enabling Constraints
    static void enable() {
        run("ALTER TABLE Orders ENABLE CONSTRAINT fk_customer_order");
        enableAll("PRODUCTS");   // بعد تحميل البيانات
        run("ALTER TABLE Staff ENABLE CONSTRAINT chk_staff_salary");
        run("ALTER TABLE Departments ENABLE PRIMARY KEY");
        // الـ FK اللي اتعطل بالـ CASCADE لازم يتفعّل لوحده
        run("ALTER TABLE Employees ENABLE CONSTRAINT fk_employee_department");
        // تفعيل بس لو متعطل: enableAll بتختار اللي status = 'DISABLED' فقط
    }

    static void disableAll(String table) {
        run("BEGIN FOR c IN (SELECT constraint_name FROM user_constraints "
                + "WHERE table_name = '" + table + "' AND status = 'ENABLED' "
                + "AND constraint_type IN ('P','U','C','R') "
                + "ORDER BY DECODE(constraint_type, 'R', 1, 2)) LOOP "
                + "EXECUTE IMMEDIATE 'ALTER TABLE " + table
                + " DISABLE CONSTRAINT ' || c.constraint_name || ' CASCADE'; "
                + "END LOOP; END;");
    }

    static void enableAll(String table) {
        run("BEGIN FOR c IN (SELECT constraint_name FROM user_constraints "
                + "WHERE table_name = '" + table + "' AND status = 'DISABLED' "
                + "ORDER BY DECODE(constraint_type, 'R', 2, 1)) LOOP "
                + "EXECUTE IMMEDIATE 'ALTER TABLE " + table
                + " ENABLE CONSTRAINT ' || c.constraint_name; "
                + "END LOOP; END;");
    }
}
