# Leaderboard Ranking System

## Overview

This project is a backend application that simulates processing quiz data from an external API. It handles duplicate responses, aggregates participant scores, and generates a leaderboard.

## Objective

* Poll the API 10 times
* Handle duplicate events correctly
* Compute total scores per participant
* Generate a sorted leaderboard
* Submit final results

## Tech Stack

* Java
* Maven
* org.json library

## Workflow

1. Poll the API 10 times with a 5-second delay between each request
2. Collect all events from responses
3. Deduplicate events using (roundId + participant)
4. Aggregate scores per participant
5. Sort participants by total score in descending order
6. Submit leaderboard

## Deduplication Logic

Each event is uniquely identified by:
(roundId + participant)

Duplicate events are ignored to avoid incorrect scoring.

## Idempotency

The API may return duplicate data across polls.
The system ensures consistent results by processing each unique event only once.

## How to Run

1. Clone repository
   git clone https://github.com/raj-kishor1/quiz-leaderboard-system.git
   cd quiz-leaderboard-system

2. Run the project
   mvn clean install
   mvn exec:java

## Sample Output

Poll 0 processed
Poll 1 processed
...
Poll 9 processed

RAW SCORES:
{Alice=280, Bob=295, Charlie=260}

FINAL LEADERBOARD:
[
{ "participant": "Bob", "totalScore": 295 },
{ "participant": "Alice", "totalScore": 280 },
{ "participant": "Charlie", "totalScore": 260 }
]

## Notes

* Duplicate API responses are handled using a Set
* A 5-second delay is maintained between polls
* API may return repeated data (idempotent behavior)
* Occasional 502 errors may occur due to server load

## Project Structure

Quiz-Leaderboard-System/
├── pom.xml
└── src/main/java/com/quiz/QuizLeaderboard.java

## Author

RAJ KISHOR
