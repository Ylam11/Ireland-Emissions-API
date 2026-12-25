# Ireland Emissions API

A Java REST API that combines Ireland's predicted greenhouse gas emissions with actual readings, so you can compare them by category. It reads the predictions from XML and the readings from JSON, matches them up and stores them in MySQL.

It started as an assignment for my Distributed Systems module at TU Dublin. I later rebuilt it with a proper login, hashed passwords and automated tests.

## How it works

1. **Read:** picks the 2023 "with existing measures" figures out of a 31,680 row XML file, skipping empty and zero values. That leaves 242 emissions.
2. **Match:** joins each one to its actual reading, using the category and gas as the key.
3. **Store:** saves them in MySQL with JPA/Hibernate, all in one transaction.
4. **Serve:** anyone can view the data. Changing or approving it needs a login.

## Built with

Java 17, JAX-RS (RESTEasy), JPA/Hibernate, MySQL, JUnit 5, Maven, Tomcat 9

## Endpoints

All start with `/emissions/api`

| Method | Path | What it does | Login |
| --- | --- | --- | --- |
| GET | `/emissions` | All emissions, or one category with `?category=1.A` | No |
| GET | `/emissions/{id}` | One emission | No |
| POST | `/emissions/load` | Read the files into the database | Yes |
| POST | `/emissions` | Add an emission | Yes |
| PUT | `/emissions/{id}` | Edit an emission | Yes |
| PUT | `/emissions/{id}/approve` | Approve it and record who did | Yes |
| DELETE | `/emissions/{id}` | Delete an emission | Yes |
| POST | `/users` | Register | No |
| GET | `/users/me` | Check your login | Yes |
| PUT | `/users/me/password` | Change your password | Yes |
| DELETE | `/users/me` | Delete your account | Yes |

## Security

- Passwords are salted and hashed with PBKDF2, and never returned by the API
- Login uses HTTP Basic, checked in one filter before any request reaches the services
- Database login comes from environment variables

## Run it

You need Java 17, Maven, MySQL and Tomcat 9.

1. Create a database: `CREATE DATABASE emissions;`
2. Set `DB_USER` and `DB_PASSWORD` as environment variables. `DB_URL` is optional.
3. Run the tests and build it: `mvn package`
4. Copy `target/emissions.war` into Tomcat's `webapps` folder and start Tomcat.
5. Register, then load the data:

```
curl -X POST -H "Content-Type: application/json" -d "{\"username\":\"me\",\"password\":\"mypassword\"}" http://localhost:8080/emissions/api/users
curl -X POST -u me:mypassword http://localhost:8080/emissions/api/emissions/load
```

Then open http://localhost:8080/emissions/api/emissions

## What I'd improve next

- HTTPS, since HTTP Basic sends the password with every request
- Admin and viewer roles, so not every user can edit
- Pages for long lists of results

## Data

- **Predicted:** [Greenhouse gas emissions projections, data.gov.ie](https://data.gov.ie/dataset/greenhouse-gas-emissions-projections)
- **Actual:** `sample-actual-2023.json` holds made-up sample values, not real readings
