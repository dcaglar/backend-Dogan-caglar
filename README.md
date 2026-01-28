# Albert Heijn Backend Technical Assignment

## Assignment

The assignment is to implement a microservice using Spring boot. The expected REST endpoints schema is described below. \
The assignment is rather open-ended and expects you to think of code structure and implementation yourself. \
Follow the requirements below and be ready to support decisions made in implementing this service.

### Endpoints

<table>
<tr>
   <td>Endpoint</td><td>Description</td><td>Request body example</td><td>Response body example</td>
</tr>
<!-- POST /deliveries -->
<tr>
   <td>POST /deliveries</td>
   <td>

   Creates a new delivery. <br>`status` is only allowed to be `IN_PROGRESS` or `DELIVERED`. For status `IN_PROGRESS` the `finishedAt` field must be `null`. For status `DELIVERED` the `finishedAt` field must be provided.
 
   </td>
   <td>

   ```json
   {
      "vehicleId": "AHV-589",
      "address": "Example street 15A",
      "startedAt": "2023-10-09T12:45:34.678Z",
      "status": "IN_PROGRESS"
   }
   ```

   </td>
   <td>

   ```json
   {
      "id": "69201507-0ae4-4c56-ac2d-75fbe27efad8",
      "vehicleId": "AHV-589",
      "address": "Example street 15A",
      "startedAt": "2023-10-09T12:45:34.678Z",
      "finishedAt": null,
      "status": "IN_PROGRESS" 
   }
   ```

   </td>
</tr>

<!-- POST /deliveries/invoice -->
<tr>
   <td>POST /deliveries/invoice</td>
   <td>
   
   Uses third party service (as defined in the [mock api](#mock-api)) to send invoices to customers.
   
   </td>
   <td>

   ```json
   {
      "deliveryIds": [
         "7167fc04-0625-49fc-98a9-8785a4a32b60"
      ]
   }
   ```

   </td>
   <td>

   ```json
   [
      { 
         "deliveryId": "7167fc04-0625-49fc-98a9-8785a4a32b60",
         "invoiceId": "e891827f-487f-4884-a8c3-77316212b81b"
      }
   ]
   ```

   </td>
</tr>

<!-- GET /deliveries/business-summary -->
<tr>
   <td>GET /deliveries/business-summary</td>
   <td colspan="2">
   
   Business wants a summary of yesterday's deliveries (Amsterdam time).<br>The summary must include how many deliveries were **started**. The summary should also include the average time between delivery start. This means if there are 3 deliveries that started at `01:00`, `03:00` and `09:00` the time between starting deliveries is `2 hours` (01:00-03:00) and `6 hours` (03:00 - 09:00) so the average is `4 hours` or `240 minutes`
   
   </td>
   <td>

   ```json
   {
      "deliveries": 3,
      "averageMinutesBetweenDeliveryStart": 240
   }
   ```

   </td>
</tr>
</table>

## Mock API
A mock API is exposed on port `8000` which is defined in the [docker-compose file](./docker-compose.yml#L4), this mock API must not be modified. The endpoint exposed in this API is used for the `/deliveries/invoice` task. The mock API exposes the following endpoint.
<!-- POST /v1/invoices -->
<table>
<tr>
   <td>Endpoint</td><td>Request body example</td><td>Response body example</td>
</tr>
<tr>
   <td>POST /v1/invoices</td>
   <td>

   ```json
   {
      "deliveryId": "7167fc04-0625-49fc-98a9-8785a4a32b60",
      "address": "Example street 15A"
   }
   ```

   </td>
   <td>

   ```json
   {
      "id": "e891827f-487f-4884-a8c3-77316212b81b",
      "sent": true
   }
   ```

   </td>
</tr>
</table>



## How to Start

The project is designed for **Zero-Config** startup. You do not need to set any environment variables or secrets manually for local development.

### Option 1: Full Docker Mode (Everything in Containers)
Use this if you want to run the entire stack (App, DB, Mock API, Migrations) as it would run in production.
```bash
# Clear everything and start fresh
docker-compose down -v --rmi all && docker-compose up --build -d
```
- **Application**: [http://localhost:8080/health](http://localhost:8080/health)
- **Database**: Port 5432 (Internal to Docker)

---


### Option 2: Local Development Mode (IDE + Infrastructure)
if you write code and wanna see your code change effect immediately
**1. Start the Infrastructure (Database & Mock API)**
```bash
docker-compose down -v --rmi all && docker-compose up database mock-api migration -d
mvn clean spring-boot:run
```
*Note: This starts the Postgres DB and Wiremock but NOT the backend application container.*

**2. Run the App from your IDE**
- Simply run the `main` function in `BackendAssignmentApplication.kt`.
- The app will automatically use `application.yml` which points to `localhost:5432`.
- **Zero Hassle**: All database secrets and URLs have safe defaults for local development.


To ensure a completely clean environment and a fresh start, follow these steps:

### 1. Destroy and Rebuild
If you already have containers running or want to reset the database volumes and images, run:
```bash
docker-compose down -v --rmi all && docker-compose up --build -d
```
This command:
- `-v`: Removes all named volumes (clears the database).
- `--rmi all`: Removes all images (ensures a fresh build).
- `--build`: Rebuilds the application image.
- `-d`: Starts the services in the background.



## Requirements
- We do not expect you to spend more than 3 hours on the assignment. You can add items to [**To-do and considerations**](#to-do-and-considerations) for anything that you wanted to do but did not have enough time to complete. In the follow-up interview this assignment will be discussed and you can elaborate/expand on decisions made in the assignment.
- Write the assignment in **Kotlin** if you are proficient with it. It's also possible to write the assignment in **Java**. However, we prefer **Kotlin** as it is our primary programming language.
- Use **Git** and commit often, so we can see the iterations made on the code.
- The above REST endpoints are implemented (also following the requirements in the description).
- The data is stored in a `database`, you can choose what type.
- This is a customer facing application, which means a website will use this data to display it to the user.
- Assume this is **production code** that will run in production at Albert Heijn and will be maintained/modified for a long time. Not all requirements for "production ready" are listed here, we expect you to decide what is necessary and to support your reasoning. Anything you weren't able to implement, think should be implemented, and other considerations should be added in the README under [**To-do and considerations**](#to-do-and-considerations).

## Where to start
- An empty application is already set up. You are expected to add the endpoint implementations yourself.
- [A docker-compose file](./docker-compose.yml) already exists that builds and runs the application. Run this to make the [mock API](#mock-api) and database (that you add yourself) available. You can use the following command `docker-compose up --build`

## Functional Requirements
- **Users** should be able to create a new delivery (In-Progress/Delivered) with automated state validation.
- **Jobs** should be able to trigger batch invoicing for delivered items via HTTP 207 Multi-Status.
- **Analysts** should be able to retrieve yesterday's delivery summary and throughput metrics.


## To-do and considerations
-Hexagonal Architecture: Strictly separated Domain, Application,
and Infrastructure layers. This ensures business logic remains pure and
testable without external dependencies.
-~~Domain/Application : implement core domain and application and unit tests(domain ann application) testing Delivery domain invariants~~
-~~Used UUIDv7 (time-ordered) for primary keys to optimize B-Tree index performance and insertion speed compared to random UUIDv4(Given uuid-v7 is not breaking the mockedapi contract)~~
-~~introduce a postgresql database for its robust ACID compliancy and natural suppport UUIDs and preventing data loss~~
-~~introduce a liquibase to manage db scheme management and create the delivery table~~
~~- in order to support high throughput use non-blocking architecture,do not block request threads,~~
~~- introduce r2dbc for a non-blocking db driver to support the high throughput. traditional approach would block .~~
~~- create db interface  for delivery save using r2dbc~~
~~create get delivery summry query, it is simply yewsterday's last delivery start - yesterday's first start date divided by number of deliveries -1 , no need to do complex read only tables, no full table scan ,using efficently delivery_started_at_idx~~
~~- create the delivery post endpoint.~~
~~- introduce invoice service endpoint~~
~~- introduce get summary endpoint.~~
~~- Control the concurrent db call(align with db connection pool)~~
~~- Control the concurrent invoice api call   in order to prevent ratelimiting in a typical prod environment.~~
~~-- Create script testing the endpoints-just curl~~
~~- Enable actuator, expose promoteheus,and check metrics~~
- create load test with k6
## Target Architecture Proposal : Event Driven Architecture(EDA)
- Currently different system is coupled to each other,practically:invoice service slow causing deliry service slow
- Also in this exercise we do check if (delivery is delivered),this is actually a sign that we need to do sth here,and it is not only invoice-service would be interested to know when a delivery is completed,
- Thats why Event Driven Architecture is the perfect candidate for a business like AH's including a complext integration, and require a reliable smooth scalable end to end flow.
- After switching to EDA, Invoice Service or PAymentService do not have to ask ddelivery service, or the other eway aropund,everything is gonna be pusshed to a event queue, and consumers simply liusten from there, if there is a change made to an entity, then domain owner simply publish an event.
- Scalable indepently.
- Also some other services would like to know when a delivery completed.
- In a typical prod environment, I woould expect invoice service to be idempotent
  given its critical financial nature,and pass deliveryid as idempotency key
- Normally I would use a different approach for invoice service, instead of an http call
  i would simply create a billint event from delivery service,and A consumer from billing would simply process invoices
  so that delivery service and billing service would be decouple from each other.
- Also given limited time i did not implement a retry logic for failures
  otherwise would implement a retry for failed ones.
- Given limited time, i assumed 1-1 reealtionship delivery invoice.
## To-do and considerations
~~-Hexagonal Architecture: Strictly separated Domain, Application,
and Infrastructure layers. This ensures business logic remains pure and
testable without external dependencies~~.
-~~Domain/Application : implement core domain and application and unit tests(domain ann application) testing Delivery domain invariants~~
-~~Used UUIDv7 (time-ordered) for primary keys to optimize B-Tree index performance and insertion speed compared to random UUIDv4(Given uuid-v7 is not breaking the mockedapi contract)~~
-~~introduce a postgresql database for its robust ACID compliancy and natural suppport UUIDs and preventing data loss~~
-~~introduce a liquibase to manage db scheme management and create the delivery table~~
~~- in order to support high throughput use non-blocking architecture,do not block request threads,~~
~~- introduce r2dbc for a non-blocking db driver to support the high throughput. traditional approach would block .~~
~~- introduce the delivery post endpoint.~~
~~- introduce invoice service endpoint~~
~~- introduce get summary endpoint.~~
~~- Control the concurrent db call(align with db connection pool)~~
~~- Control the concurrent invoice api call   in order to prevent ratelimiting in a typical prod environment.~~
- in ar rea;ll prod environemtn I wuld not set any password or credentials to env variable,its not safe,instead Azure Key Vault Provider or Credhub are secure solutions, where you push it once sencrypted its difficult to see plan text
- in azure devops pipelinee, if needed i would use azure library variable and store it as secret
- Given limited time , no authentication normally both delivery service and inbvoice service should not accept unauthenitcated reqiuests,also maybe make invoice/delivery service internally accesible only
## Target Architecture Proposal : Event Driven Architecture(EDA)
- Currently different system is coupled to each other,an external service is slow or down,this would directly impact delivery service
- Also some other services would like to know when a delivery completed.
- In a typical prod environment, I woould expect invoice service to be idempotent
  given its critical financial nature,and pass deliveryid as idempotency key
```mermaid
graph LR
subgraph "Delivery Microservice (Producer)"
direction TB
API[Delivery API] --> TX[Atomic Transaction]

        subgraph TX
            A["updateDeliveryStatus(DELIVERED)"]
            B["OutboxEvent(ORDER_DELIVERED)"]
        end

        B --> Relay[Event Dispatcher]
        Relay -- "3. Mark Event PROCESSED" --> B
    end

    subgraph "Message Bus"
        Kafka{Kafka}
    end

    Relay -- "1. Publish Event" --> Kafka

    %% Consumers
    subgraph "Invoice Microservice"
        Kafka --> Inv[Invoice Worker]
    end

    subgraph "Payment Microservice"
        Kafka --> Pay[Payment Worker]
    end

    subgraph "Inventory Microservice"
        Kafka --> Invnt[Inventory Worker]
    end

    %% Styling
    style TX fill:#f9f,stroke:#333
    style B fill:#fff4dd,stroke:#d4a017
    style Kafka fill:#dfd,stroke:#333,stroke-width:4px
```
- Also given limited time i did not implement a retry logic for failures
  otherwise would implement a retry for failed ones.
- Given limited time, i assumed 1-1 reealtionship delivery invoice.
## Sending in the assignment
- We expect a docker compose file that we can run with `docker-compose up` which should start up a functional application at port 8080 (including dependencies like a database).
- Create a pull request with your changes. Notify us via e-mail when the assignment is ready for review.

Thank you for your interest and time invested into making this assignment.
