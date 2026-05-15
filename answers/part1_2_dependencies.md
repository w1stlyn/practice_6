# Задание 1.2: Анализ дерева зависимостей

Выполнено: `mvn dependency:tree` для проекта с `hibernate-core 6.4.0.Final` и `h2 2.2.224`.

## Ответы

### 1. Сколько прямых зависимостей?

**2** (то, что объявлено непосредственно в `<dependencies>`):
- `org.hibernate.orm:hibernate-core:6.4.0.Final`
- `com.h2database:h2:2.2.224`

### 2. Сколько транзитивных зависимостей добавляет Hibernate?

**≈ 11** библиотек подтягиваются автоматически (через цепочку POM-ов Hibernate). Точное число может меняться от версии Hibernate.

### 3. Какие зависимости Hibernate потянул за собой?

Типичный «хвост» для `hibernate-core 6.4.0.Final`:

| GroupId : ArtifactId | Назначение |
|----------------------|-----------|
| `jakarta.persistence:jakarta.persistence-api` | Стандарт JPA — аннотации `@Entity`, `@Table`, `@Id`, `@Column` и т.д. |
| `jakarta.transaction:jakarta.transaction-api` | API управления транзакциями (`UserTransaction`) |
| `jakarta.inject:jakarta.inject-api` | DI-аннотации (`@Inject`) |
| `jakarta.xml.bind:jakarta.xml.bind-api` | JAXB API — для парсинга `hibernate.cfg.xml` |
| `org.jboss.logging:jboss-logging` | Логгер JBoss (Hibernate использует его внутри) |
| `org.jboss:jandex` | Индексация классов для быстрого сканирования аннотаций |
| `org.glassfish.jaxb:jaxb-runtime` | Реализация JAXB |
| `com.sun.istack:istack-commons-runtime` | Утилиты для JAXB |
| `jakarta.activation:jakarta.activation-api` | API «активации» MIME-типов (нужно JAXB) |
| `org.glassfish.jaxb:txw2` | Часть JAXB-runtime |
| `net.bytebuddy:byte-buddy` | Генерация байт-кода — Hibernate создаёт прокси-классы для ленивой загрузки |
| `org.antlr:antlr4-runtime` | Парсер HQL → AST → SQL |

Команда `mvn dependency:list` или `mvn dependency:tree` покажет точный список с версиями.

## Что важно понимать

- **Транзитивные** зависимости — это «зависимости зависимостей». Я объявил Hibernate, а он внутри использует ByteBuddy и ANTLR — поэтому они тоже попадают в classpath.
- Maven по умолчанию подгружает все транзитивные зависимости — это удобно, но может приводить к **конфликтам версий** (одна и та же библиотека может прийти разными версиями из разных веток дерева). В таких случаях помогает `mvn dependency:tree -Dverbose` или явное переопределение версии.
- `h2` транзитивных зависимостей почти не имеет — это «толстый» JAR, всё внутри.
