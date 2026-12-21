# Log Storage Server

## Objective

Design and implement a Log Storage Server using Java. The system should receive log messages (individual log lines) from multiple remote servers and store them in a fast and efficient storage layer. The stored logs must be organized in a time-series format, allowing efficient retrieval based on time ranges and other relevant criteria.

## Requirements

- Use Java as the primary programming language.
- The system must accept log messages from multiple remote servers.
- The system must support efficient storage and retrieval of log messages.
- Log data must be organized and accessible in a time-series format.
- The system should be designed with performance, reliability, and scalability in mind.

## Design Considerations

There are various architectural and technical challenges involved in designing such a system. You are expected to independently analyze the problem, identify the important challenges, evaluate possible solutions, and make appropriate architectural and implementation decisions. The solution should demonstrate your ability to design and implement a production-oriented backend system.


## Architecture

This MVP project contains three main services (base on a microservice architecture). Ingestion API service and the indexing service communicate asynchronously using Kafka**Kafka**.
**Elasticsearch** is used as the the efficient storage and search engine.
you can see the architecture in the below figure:


![alt text](readme-data/Diagram.png)


Services details are:

1. **ingestion-api-service:** This service receives log data using a restfull api and put the data to **Kafka**.

2. **index-service:** This service receives data from **Kafka** and indexes them to **Elasticsearch**.

3. **search-service:** This service receives user's queries and provide related results using **Elasticsearch**
   .

**Development Stack:** Java, Spring Boot, Elasticsearch, Kafak, Swagger, Docker, Docker Compose, Maven

## Build and Run

I used Maven to manage dependencies and build the project, and designed docker files and docker compose to build and run
the project easily. So you must have maven, docker and docker compose installed on your device and follow this steps to
run the project:

**1. Get the project from git:** You can get the project from GitHub using `clone` command.

```
git clone https://github.com/alimahmoudi72/log-storage.git
```

**2. Build all services:** You can build all services by running `mvn clean package` command in the root directory of project.

```
cd log-storage/
mvn clean package
```

**3. Run the project:** After building the project, you can easily build docker images of services and run them and
their dependencies (like Elasticsearch and Kafka) using **docker-compose**.

```
docker-compose up -d
```

Docker will download all of needed images (in the first run) and run the project so this phase may take a while, wait until all the services are up.

## How to use?

To use the project you have to insert the data with the standard format to the system and try to retrieve related logs
regarding given queries. I have designed two restfull apis to achieve this. one endpoint for data entry and the other
one to fetch data:

**1. Data entry:**
You can import data to the project using the ingestion-api-service which is easily accessible from swagger ui with this address:

http://localhost:8081/swagger-ui/index.html

In this endpoint you can import list of log requests, each contains source service name and raw log json text.
Raw log json fields: timestamp, source,application, level, message, requestId, traceId, spanId.

To maintain consistency across services sending their log data, it is recommended to emit the timestamp field in the UTC time zone.
timestamp can not be older than 7 days ago.
 
sample of entry data:
```
[
  {
    "source": "service-1",
    "rawLog": "{\"timestamp\":\"2026-12-20T18:40:48Z\",\"source\":\"service-1\",\"application\":\"service-1-app\",\"level\":\"ERROR\",\"message\":\"connection timeout\",\"requestId\":\"test-service-1\",\"traceId\":\"test-service-1\",\"spanId\":\"test-service-1\"}"
  }
]
```

Endpoint address:
http://localhost:8081/api/v1/ingestion/

Here are the screenshots of ingestion api endpoint (swagger):

![alt text](readme-data/ingestion-service.png)


**2. Fetch data:**
You can fetch persisted log entries regarding a given query using the search endpoint implemented in search-service which is easily
accessible from swagger ui with this address:

http://localhost:8083/swagger-ui/index.html

Endpoint address:
http://localhost:8083/api/v1/search

Here are the screenshots of search api endpoint (swagger):

![alt text](readme-data/search-service.png)

this endpoint gets some parameters:

| parameter | description |
| :---:   | :---: |
| startTime  | start time, retrieval of log entries with timestamps greater than  this parameter   |
| endTime  | endTime, retrieval of log entries with timestamps less than  this parameter   |
| source  | filter log entries with given source parameter   |
| level  | filter log entries with given level parameter   |
| message  | filter log entries containig given message parameter   |
| traceId  | filter log entries with given traceId parameter   |
| page  | results page number (default: 0)   |
| size  | results number in each page (default: 20)   |

## Explanation

This architecture was designed and implemented considering the task’s requirements such as scalability and reliability considerations. The use of Kafka guarantees durability of incoming logs, while both Kafka and Elasticsearch offer excellent scalability and monitoring capabilities.
At scale, it is recommended to create log indices on a daily basis and store each day’s logs in its corresponding daily index. This approach also makes purging older data significantly easier.
Moreover, tools like Logstash and Fluentd (ELK/EFK stack) can be utilized to automate log forwarding, buffering, and storage. A major advantage of these tools is their ease of handling diverse data formats.


