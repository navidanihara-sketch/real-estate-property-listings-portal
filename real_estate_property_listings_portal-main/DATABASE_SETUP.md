# PostgreSQL setup for the real-estate portal

Each member has their own local `realestate` database. Share the code and SQL scripts through Git, not your personal test data.

## Add this package to the repository

1. Start on `feature/database-setup`, created from the latest `develop` with a clean working tree.
2. Copy `db/` and this guide into the project root (beside `pom.xml`).
3. Merge `src/main/resources/application.properties` into your current file. Remove `app.data.directory`; preserve any other settings you have added. The upload directory in this package is `uploads/properties`.
4. The supplied `pom.xml` is based on the project ZIP you shared on 3 October. It only adds `spring-boot-starter-data-jpa` and the runtime `postgresql` driver. If you have changed your POM since then, add those two dependencies to your current POM instead of replacing it. No Spring Boot or Java version upgrade is included.
5. Append the new local-secret/upload exclusions from the supplied `.gitignore` to your current `.gitignore` if it has changed. Ignoring a file does not untrack an already committed file.
6. Delete the old root `data/` folder only after preserving anything needed. Remove old text-file read/write code if present. Keep feature packages and templates.
7. Reload Maven in IntelliJ.

This is a database setup package, not a replacement for the whole project. It contains no Java feature implementations.

## Set up PostgreSQL locally

1. Start PostgreSQL and open pgAdmin.
2. Under your local server, right-click Databases, choose Create > Database, and name it `realestate`.
3. Select that database, open Query Tool, and run the entire `db/schema.sql` file.
4. After success, run the entire `db/seed.sql` file once.
5. Run `db/verify.sql`. Expected row counts: users 3, agents 1, properties 2, inquiries 2, favorites 1, reviews 2.

These SQL files use PostgreSQL syntax and the public schema. No extensions are required. They deliberately do not drop existing tables. Use a fresh database. If a script fails, run `ROLLBACK;`, fix the cause and retry. Do not rerun the schema or seeds on your working database as an update procedure.

## Connect Spring Boot

In Run > Edit Configurations, select your application and add Environment variables (enable the option if hidden):

```text
DB_URL=jdbc:postgresql://localhost:5432/realestate
DB_USERNAME=your_local_postgresql_username
DB_PASSWORD=your_local_postgresql_password
```

Use your own password; do not commit it or a run configuration containing it. The URL defaults to the value above if DB_URL is absent; set it explicitly if you use a different port. Start the application after configuring these variables. A `.env` file is not loaded automatically by this configuration.

`ddl-auto=validate` checks mapped entities against the database and does not create/alter tables. `spring.sql.init.mode=never` keeps scripts from running automatically at startup. The SQL files are manually run from the root `db/` folder. `open-in-view=false` means services should load the data needed by a Thymeleaf page before returning it, using transactions/DTOs where necessary.

## Shared tables and IDs

| Module | Table | Primary key |
|---|---|---|
| User | users | user_id |
| Agent | agents | agent_id |
| Property | properties | property_id |
| Inquiry/viewing | inquiries | inquiry_id |
| Favorite | favorites | favorite_id |
| Review | reviews | review_id |

The existing Java project uses `favorite`, so this package uses `favorites` (not `favourites`). Use explicit entity/table mappings to these names.

- User 1 is the sample buyer, user 2 the owner, user 3 the agent's account.
- Agent 1 belongs to user 3. A user can have at most one agent profile.
- Property 1 belongs to user 2 and is managed by agent 1.
- Property 2 belongs to user 2 and has no agent.
- IDs 1-99 are reserved for sample records. Generated IDs start at 100 in every table. For new application records, omit the ID in inserts and let PostgreSQL assign it.
- Sample accounts contain a deliberate non-login password marker. They are for relationships/repository tests, not login. User Management must create test accounts using its password encoder. Never treat the marker as a usable password.

## Rules every module follows

Use Java `Long` for IDs with `GenerationType.IDENTITY`, `BigDecimal` for NUMERIC prices/areas, and `OffsetDateTime` (or an agreed compatible time type) for TIMESTAMPTZ. Map status/type values as strings, for example with `@Enumerated(EnumType.STRING)`. Persist required values; a Java null does not automatically use a database default.

Use LKR for all prices; RENT prices mean monthly rent. Area is square feet. Phone numbers are strings. Store lowercase, trimmed emails; the database requires this and prevents duplicates. Show stored timestamps in Asia/Colombo in the UI.

An ordinary user has role MEMBER. ADMIN is assigned separately, never selected in public registration. An agent is identified by the linked agent profile; property ownership is identified by owner_id. One user can buy, own and act as an agent.

Each property requires an owner; agent_id is optional. Each inquiry requires an existing buyer and property. The recipient is the property's assigned agent or, if absent, its owner. Changing the assigned agent changes who manages current inquiries; historical recipient tracking is not included in this initial schema.

| Field | Allowed values |
|---|---|
| property_type | HOUSE, APARTMENT, LAND, COMMERCIAL |
| listing_type | SALE, RENT |
| property status | AVAILABLE, SOLD, RENTED, UNAVAILABLE |
| inquiry_type | GENERAL, VIEWING |
| GENERAL status | PENDING, ANSWERED, CANCELLED |
| VIEWING status | PENDING, APPROVED, REJECTED, COMPLETED, CANCELLED |
| favorite category | INTERESTED, VISIT_SOON, COMPARE, HIGH_PRIORITY |
| review status | PUBLISHED, HIDDEN |

General inquiries have no viewing time; viewing requests must have one. Services check that new/revised viewing times are in the future and enforce valid status transitions. Cancellation updates status; it is not a database deletion.

A user can save a property only once. A review must target exactly one property OR agent and have a rating from 1 to 5. Several reviews by the same user are allowed in this initial schema; agree any tighter rule before changing it.

All foreign keys use ON DELETE RESTRICT. Deleting a referenced user/property/agent is blocked until related records are handled deliberately. There are no automatic cascade deletions. Use users.is_active for account deactivation and property status UNAVAILABLE for retiring a listing where appropriate. Services must enforce is_active and permissions.

created_at/updated_at default on insertion only. For tables with updated_at, update that field in Java whenever a record changes; there is no automatic database update trigger. Database constraints do not replace service authorization: derive the user from login and check ownership for every protected action.

## Parallel work and schema changes

Use the seed records while other modules are unfinished. Your service should call agreed lookup methods; do not duplicate another module's logic. Controllers should call services, and repositories should perform database access.

Discuss schema changes with the leader. The leader supplies reviewed SQL updates with a clear execution order and keeps the fresh schema in sync. Do not change column names/types/keys silently or enable ddl-auto=update to make mismatches disappear. Entity inheritance strategies must be agreed with the schema before creating subclasses.

## Commit the setup

After testing locally, stage only the intended files:

```bash
git add db DATABASE_SETUP.md pom.xml .gitignore src/main/resources/application.properties
git status
git commit -m "Add PostgreSQL schema, sample data and connection configuration"
git push -u origin feature/database-setup
```

If you removed tracked text files from data/, stage their deletions separately after review. Open a pull request into develop. Members then pull the setup and create their own local database. Test integration on a clean database; do not combine everyone's personal test records.

## Verification scope

The included schema and seed are checked separately from the Spring application. Full application startup still needs your local PostgreSQL credentials, Maven dependencies and entity mappings. No feature implementation is included.

References: PostgreSQL constraints documentation (https://www.postgresql.org/docs/current/ddl-constraints.html) and Spring Boot database initialization (https://docs.spring.io/spring-boot/how-to/data-initialization.html).
