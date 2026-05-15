# Практическое занятие 6: Системы сборки, JDBC и Hibernate

Решения практической работы №6 по дисциплине «Современные технологии программирования».

Источник: https://aliebraheem-fun.github.io/Modern-Programming-Technologies/#/practice6

## Стек

- **Java 21**
- **Maven 3.9+**
- **H2 Database** (in-memory) — `2.2.224`
- **Hibernate ORM** — `6.4.0.Final` (Jakarta Persistence)

## Структура

```
practice_6/
├── pom.xml                     ← Maven-конфигурация: H2, Hibernate, exec-plugin
├── src/main/
│   ├── java/com/movies/
│   │   ├── MovieJDBC.java                 ← Задача 1: CRUD через чистый JDBC
│   │   ├── dao/                            ← Задача 2: DAO-паттерн
│   │   │   ├── Movie.java
│   │   │   ├── MovieDAO.java               ← интерфейс
│   │   │   ├── MovieDAOImpl.java           ← реализация
│   │   │   └── DAOTest.java                ← демо
│   │   ├── orm/                            ← Задача 3: Hibernate
│   │   │   ├── Movie.java                  ← Entity-класс
│   │   │   └── HibernateMain.java
│   │   └── extras/                         ← Часть 4
│   │       ├── BankTransfer.java           ← 4.1 транзакции JDBC
│   │       ├── PaginationDemo.java         ← 4.2 пагинация в Hibernate
│   │       └── AggregationDemo.java        ← 4.3 агрегация HQL
│   └── resources/
│       └── hibernate.cfg.xml
└── answers/
    ├── part1_2_dependencies.md             ← Анализ дерева зависимостей
    ├── part2_1_jdbc_questions.md           ← LIKE / PreparedStatement
    ├── part3_2_entity_annotations.md       ← @Entity / @Table / @Column
    ├── part3_3_hibernate_questions.md      ← HQL vs SQL, Criteria, Session
    ├── part4_3_aggregation_questions.md    ← COUNT, uniqueResult
    └── part5_questions.md                  ← 12 контрольных вопросов
```

## Сборка и запуск

```bash
# Скомпилировать
mvn compile

# Запустить любой main:
mvn exec:java -Dexec.mainClass="com.movies.MovieJDBC"
mvn exec:java -Dexec.mainClass="com.movies.dao.DAOTest"
mvn exec:java -Dexec.mainClass="com.movies.orm.HibernateMain"
mvn exec:java -Dexec.mainClass="com.movies.extras.BankTransfer"
mvn exec:java -Dexec.mainClass="com.movies.extras.PaginationDemo"
mvn exec:java -Dexec.mainClass="com.movies.extras.AggregationDemo"

# Очистка
mvn clean

# Дерево зависимостей
mvn dependency:tree
```
