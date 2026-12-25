# Company database (Java + SQLite)

A console application over the database of a fictional software company: employee CRUD, reports across projects, tasks, documents, servers and computers, and schema management. Built as the final project of a university database course and later restructured.

## Run

Requires JDK 17+ and Maven.

```bash
mvn verify
java -jar target/company-database-1.0.0.jar            # uses ./company.db
java -jar target/company-database-1.0.0.jar my.db      # or any other file
```

The database file is created with the schema and sample data on first start, so there is nothing to set up.

## Structure

| Class | Role |
|---|---|
| `Database` | opens the connection, enables foreign keys, creates the schema on first use |
| `EmployeeRepository` | create / read / update / delete employees |
| `Reports` | read-only queries |
| `SchemaService` | create, rename, extend and drop tables |
| `ConsoleApp` | the text menu; contains no queries of its own |

The schema and sample data are in [`src/main/resources/schema.sql`](src/main/resources/schema.sql).

## Design notes

- **Values are always bound as parameters.** Identifiers and column types cannot be bound in JDBC, so `SchemaService` checks names against a strict pattern and types against a whitelist. The one exception is the "Run your own SQL" menu entry, which runs what the user typed on purpose.
- **Dates are Jalali text in `yyyy/MM/dd`.** That format sorts correctly as text; any other input is rejected instead of silently giving wrong results.
- **Every statement and result set is closed** with try-with-resources, and one connection is used for the whole session.

## Tests

`mvn test` runs against in-memory SQLite and covers CRUD, constraints, every report, the table lifecycle, injection attempts through identifiers, and the menu itself.

`homeworks/` holds the original lab submissions.
