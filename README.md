# Java Seminar — Pizza Archive

A Spring Boot app for browsing pizza prices and historical orders, viewing a
sales chart, and managing the pizza catalogue.

**Team:** Fahim Muntashir Ratul (H1566N) and Md Aminul Islam (PQFBDZ).

| Team member | Contribution |
| --- | --- |
| Aminul | Foundation, database import, Chart.js report, and admin CRUD |
| Fahim | Authentication, contact messages, REST API, and deployment configuration |

## Run locally

Use Java 17 and Maven. Put `category.txt`, `pizza.txt`, and `order.txt` from
the course dataset in `data/pizza/`. Run `PizzaApplication` in IntelliJ
and open http://localhost:8080/. The app imports the dataset into local H2.

For the first admin login, set `PIZZA_ADMIN_PASSWORD` in your local run
configuration before startup. The username is `admin`.

## REST API

Public reads use `GET /api/pizzas` and `GET /api/pizzas/{id}`.
Admin writes use HTTP Basic authentication and the header
`X-Pizza-Client: pizza-archive`. Import `Pizza.postman_collection.json`
to test the endpoints locally.

## Assets and course material

- [Bootswatch Minty](https://bootswatch.com/minty/) and [Bootstrap](https://getbootstrap.com/), MIT.
- [Chart.js](https://www.chartjs.org/), MIT.
- [Pizza photograph](https://images.unsplash.com/photo-1574071318508-1cdbab80d002) from Unsplash.
- Pizza dataset and Authentication examples provided by the course.