# **Real-Time Cricket Match Processing System – Base Project Outline**

I recommend building this as an **event-driven Spring Boot microservices application using Apache Kafka**, where multiple cricket matches can run simultaneously and each match's score is processed independently.

The goal is to simulate the backend architecture of a platform like Cricbuzz or ESPNcricinfo.

We'll first establish the architecture, services, responsibilities, event flow and database structure. Then you can implement each service incrementally.

# **1. Project objectives**

Your application should support:

1. Multiple cricket matches running simultaneously.
2. Multiple matches receiving ball-by-ball updates.
3. Real-time score calculation.
4. Player and team statistics.
5. Live score broadcasting to clients.
6. Match history and scorecard generation.
7. Horizontal scaling of Kafka consumers.
8. Fault tolerance and event replay.

**Example scenario:**

Imagine these three matches are running simultaneously:

| Match ID | Match                       | Status |
| -------- | --------------------------- | ------ |
| M101     | India vs Australia          | LIVE   |
| M102     | England vs Pakistan         | LIVE   |
| M103     | South Africa vs New Zealand | LIVE   |

All three matches generate ball-by-ball events independently.

Your system must process all three without mixing their scores or losing the ordering of events within a match.

# **2. High-level architecture**

[Building Scalable Backend Architecture with Redis and Kafka | Anurag Singh posted on the topic | LinkedIn](https://images.openai.com/static-rsc-4/oB84e5_39KXjHCWEMbLOT87mLaR7EHyCL0b8ahshB-MXb5YB-brRXpz2UWs1ktMAvZd_TZqYd9S6R9_7w0j44aTwuh9AP-iMaQu50MpwRAm9MvtHmvivM0QRv5mlhvJz60BuDUqBLj63A9PtDDJU7oyE1BAkHuyxM0bvkxYPgrM?purpose=inline)

[linkedin.com](https://www.linkedin.com/posts/anurag-singh-783b14254_backend-systemdesign-redis-activity-7444941617444249601-SVIS?utm_source=chatgpt.com)

Here is the architecture I recommend:

```plaintext
                  CLIENT APPLICATION
                         |
                         v
                    API GATEWAY
                         |
          +--------------+--------------+
          |              |              |
          v              v              v
     Match Service   Score Service   Player Service
          |              |              |
          v              |              |
       PostgreSQL        |              |
                         |
                         v
                  KAFKA CLUSTER
                         |
             cricket-ball-events
                         |
             +-----------+-----------+
             |           |           |
             v           v           v
          Consumer 1  Consumer 2  Consumer 3
             |           |           |
             +-----------+-----------+
                         |
                         v
                  Score Processing
                         |
               +---------+---------+
               |                   |
               v                   v
          PostgreSQL             Redis
               |                   |
               +---------+---------+
                         |
                         v
                  Live Score Service
                         |
                         v
                     SSE / REST
                         |
                         v
                  CLIENT APPLICATION
```

This is the initial architecture. We can add analytics, notifications and player-statistics consumers later.

# **3. Microservices and responsibilities**

I suggest starting with these six microservices.

**1. Match Service**

Core service

Responsibilities:

- Create a cricket match.
- Register participating teams.
- Define match format (T20, ODI, Test).
- Manage match lifecycle.
- Maintain toss details and innings information.

APIs:

```http
POST /api/matches
GET  /api/matches/{matchId}
GET  /api/matches/live
PUT  /api/matches/{matchId}/status
```

Database: `match_db`

**2. Score Processing Service**

Most important service

Responsibilities:

- Consume ball-by-ball events from Kafka.
- Calculate runs, wickets and overs.
- Calculate extras.
- Maintain innings score.
- Handle run-outs, wickets and boundaries.
- Ensure event ordering.
- Persist score updates.

Database: `score_db`

**3. Ball Event Producer Service**

Responsibilities:

- Simulate ball-by-ball events.
- Generate events for multiple simultaneous matches.
- Publish events to Kafka.
- Support multiple producer instances.
- Generate realistic cricket scenarios.

This service simulates the scoring operators who enter match events.

**4. Player Statistics Service**

Responsibilities:

- Maintain player profiles.
- Track batting statistics.
- Track bowling statistics.
- Calculate strike rates.
- Calculate economy rates.
- Maintain player performance history.

Database: `player_db`

**5. Live Score Service**

Responsibilities:

- Provide live score APIs.
- Read frequently accessed scores from Redis.
- Push real-time updates using Server-Sent Events (SSE).
- Allow clients to subscribe to individual matches.

**6. Notification Service**

Responsibilities:

- Notify users about wickets.
- Notify users about boundaries.
- Notify users about innings completion.
- Notify users about match results.

This service independently consumes Kafka events.

# **4. Most important: Kafka architecture**

This is where your project becomes interesting from a distributed-systems perspective.

You have multiple matches, multiple producers and multiple consumers.

I recommend the following initial Kafka topic:

```plaintext
Topic: cricket-ball-events

Partitions: 6
Replication Factor: 3 (if using a 3-broker cluster)
```

### **Message key strategy**

Always use `matchId` as the Kafka message key.

Example:

| Match ID | Event  | Kafka partition |
| -------- | ------ | --------------- |
| M101     | Ball 1 | P0              |
| M101     | Ball 2 | P0              |
| M101     | Ball 3 | P0              |
| M102     | Ball 1 | P2              |
| M102     | Ball 2 | P2              |
| M103     | Ball 1 | P4              |

The actual partition assignments depend on Kafka's partitioner and available partitions.

**Why use matchId as the key?**

Kafka guarantees ordering within a partition, not across partitions.

By using `matchId` as the key:

- Events belonging to the same match go to the same partition.
- Events belonging to different matches can be processed in parallel.
- You can scale consumer instances horizontally.

### **Consumer group architecture**

For example:

```plaintext
Topic: cricket-ball-events
Partitions: 6

Consumer Group: score-processing-group

        Kafka
          |
   +------+------+------+
   |      |      |      |
  P0     P1     P2     P3     P4     P5
   |      |      |      |      |      |
   +------+------+------+      |      |
          |                    |      |
       Consumer 1           Consumer 2
```

Conceptually:

- Consumer 1 owns partitions P0–P3.
- Consumer 2 owns partitions P4–P5.

The actual assignment is managed by Kafka's consumer group protocol.

Important rules:

1. One partition is assigned to only one consumer in a consumer group at a time.
2. One consumer can process multiple partitions.
3. Consumers in the same group divide the workload.
4. Different consumer groups independently receive the same events.

For example:

| Consumer group         | Purpose                     |
| ---------------------- | --------------------------- |
| score-processing-group | Calculate match scores      |
| player-stats-group     | Calculate player statistics |
| notification-group     | Generate notifications      |
| analytics-group        | Generate analytics          |

This means one ball event can be consumed independently by all four groups.

**Important scaling limitation:** With six partitions, one consumer group can have at most six active consumers for this topic. If you need more parallelism, you must plan partition capacity accordingly.

Also, don't process multiple events concurrently within the same partition if you need strict score-update ordering.

# **5. Ball-by-ball event structure**

You need a common event contract shared between producers and consumers.

For example, when a bowler delivers a ball:

```json
{
  "eventId": "EVT10001",
  "matchId": "M101",
  "innings": 1,
  "over": 0,
  "ball": 1,
  "striker": "P101",
  "nonStriker": "P102",
  "bowler": "P201",
  "eventType": "BALL_COMPLETED",
  "runs": {
    "batRuns": 4,
    "extras": 0,
    "totalRuns": 4
  },
  "wicket": false,
  "timestamp": "2026-12-25T18:30:00Z"
}
```

You can extend this event with:

- Extra type: WIDE, NO_BALL, BYE, LEG_BYE.
- Wicket type: BOWLED, CAUGHT, RUN_OUT, LBW.
- Dismissed player.
- Fielder information.
- Boundary information.

Use a versioned event schema as the project grows.

**One important cricket rule:** A wide or no-ball does not count as a legal delivery. Therefore, your over and ball calculations must distinguish legal deliveries from total deliveries.

# **6. Database design**

Initially, use separate PostgreSQL databases or schemas for each service. Each service should own its data.

Here is a suggested initial schema.

**Match Service**

| Table       | Important columns                             |
| ----------- | --------------------------------------------- |
| matches     | id, format, status, venue                     |
| teams       | id, name                                      |
| match_teams | match_id, team_id                             |
| innings     | id, match_id, innings_number, batting_team_id |

**Score Service**

| Table         | Important columns                           |
| ------------- | ------------------------------------------- |
| innings_score | innings_id, runs, wickets, legal_balls      |
| ball_events   | event_id, match_id, innings_id, sequence_no |
| over_summary  | innings_id, over_number, runs, wickets      |

**Player Service**

| Table         | Important columns                              |
| ------------- | ---------------------------------------------- |
| players       | id, name, country                              |
| batting_stats | player_id, runs, balls, fours, sixes           |
| bowling_stats | player_id, wickets, runs_conceded, legal_balls |

**Redis**

Use Redis for frequently accessed data:

```plaintext
match:M101:score
match:M102:score
match:M103:score
```

This will allow your live score APIs to respond without querying PostgreSQL every time.

# **7. Complete event flow**

Let's understand how everything works when a ball is delivered.

1. **Match Service**

   Creates match M101 and initializes the first innings.

2. **Ball Event Producer**

   Generates a ball event for M101 and publishes it to Kafka using M101 as the key.

3. **Kafka**

   Routes the event to the partition assigned to M101.

4. **Score Processing Service**

   Consumes the event, validates it and calculates the updated score.

5. **PostgreSQL + Redis**

   Persists the score and updates the cached live score.

6. **Player Statistics Service**

   Independently consumes the event and updates batting and bowling statistics.

7. **Notification Service**

   Checks whether the event requires a notification, such as a wicket or boundary.

8. **Live Score Service**

   Pushes the latest score to subscribed clients using SSE.

# **8. Recommended project structure**

Use a single Git repository with a Maven multi-module structure.

```plaintext
cricket-processing-system/
│
├── pom.xml
│
├── common/
│   ├── common-dto/
│   ├── common-events/
│   └── common-exceptions/
│
├── infrastructure/
│   ├── docker-compose.yml
│   ├── kafka/
│   ├── postgres/
│   └── redis/
│
├── services/
│   ├── api-gateway/
│   ├── match-service/
│   ├── ball-producer-service/
│   ├── score-processing-service/
│   ├── player-statistics-service/
│   ├── live-score-service/
│   └── notification-service/
│
├── docs/
│   ├── architecture.md
│   ├── kafka-design.md
│   └── api-documentation.md
│
└── README.md
```

I recommend Java 21 and Spring Boot 3.x.

# **9. Development roadmap**

Don't try to implement everything simultaneously. Follow this order.

## **Phase 1 – Foundation**

Start here

- Create Maven multi-module project.
- Set up PostgreSQL, Redis and Kafka using Docker Compose.
- Create Match Service.
- Create Ball Event Producer.
- Create Kafka topic with 6 partitions.
- Publish and consume ball events.

**Phase 2 – Score Processing**

- Implement score calculation engine.
- Implement innings management.
- Handle extras and wickets.
- Persist ball-by-ball events.
- Implement event idempotency.
- Update Redis live scores.

**Phase 3 – Multiple Matches and Scaling**

- Run at least 3 simultaneous matches.
- Generate events from multiple producers.
- Run multiple score consumer instances.
- Verify ordering per match.
- Test Kafka consumer rebalancing.
- Test application restart and event recovery.

**Phase 4 – Additional Services**

- Player Statistics Service.
- Live Score Service.
- SSE implementation.
- Notification Service.

**Phase 5 – Enterprise Features**

- Resilience4j.
- Dead Letter Topics.
- Retry mechanisms.
- Prometheus + Grafana.
- Integration tests with Testcontainers.
- Dockerize all services.

# **10. Technology stack**

| Component         | Technology                         |
| ----------------- | ---------------------------------- |
| Language          | Java 21                            |
| Framework         | Spring Boot                        |
| Communication     | REST + Kafka                       |
| Messaging         | Apache Kafka 4.x                   |
| Database          | PostgreSQL                         |
| Cache             | Redis                              |
| Gateway           | Spring Cloud Gateway               |
| Discovery         | Eureka (optional initially)        |
| Real-time updates | SSE                                |
| Fault tolerance   | Resilience4j                       |
| Containerization  | Docker                             |
| Monitoring        | Prometheus + Grafana               |
| Testing           | JUnit 5 + Mockito + Testcontainers |

# **11. Important architectural decisions**

Before writing code, I want you to establish these five principles.

**1. Match isolation**

Every event must contain a `matchId`. Never maintain global score state shared across matches.

**2. Event ordering**

Use `matchId` as Kafka's key. Additionally, introduce an innings-specific sequence number so you can detect duplicate, missing or out-of-order events.

**3. Idempotency**

Kafka consumers can receive events again after failures or rebalancing. Use a unique `eventId` and database constraints to prevent duplicate score updates.

**4. Event sourcing vs conventional persistence**

For your first implementation, store immutable ball events and maintain a separately updated score projection. This gives you the ability to reconstruct scores by replaying events without implementing a complete event-sourcing framework.

**5. Failure recovery**

Never assume Kafka delivery automatically guarantees correct business processing. Consider database transactions, offset commits, retries and the transactional outbox/inbox patterns.

# **12. Your first implementation milestone**

I would deliberately keep the first milestone small.

Milestone 1

**Multiple matches publishing and consuming Kafka events**

Your first working demonstration should look like this:

```plaintext
Producer Service 1       Producer Service 2
       |                        |
       v                        v
   Match M101               Match M102
       |                        |
       v                        v
       +----------+-------------+
                  |
                  v
              Kafka Topic
           (6 partitions)
                  |
          +-------+-------+
          |               |
          v               v
       Consumer 1      Consumer 2
          |               |
          v               v
       Match M101      Match M102
       Score Logs      Score Logs
```

At this stage, don't worry about frontend, player statistics or notifications.

Your success criteria:

- Three matches can publish events simultaneously.
- Each match's events remain ordered.
- Different matches can be processed concurrently.
- Adding another consumer triggers Kafka rebalancing.
- Restarting a consumer doesn't cause duplicate score updates.

**My suggestion:** Start by implementing Match Service, Ball Producer Service and Score Processing Service. These three services form the foundation of the entire project.

Once these work correctly, the remaining services become much easier to develop.
