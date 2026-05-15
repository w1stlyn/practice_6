# Задание 3.3: Вопросы по работе с Hibernate

## 1. Чем HQL отличается от SQL?

**HQL (Hibernate Query Language)** — это объектно-ориентированный язык запросов Hibernate.

Главные отличия:

| Свойство | SQL | HQL |
|----------|-----|-----|
| Что в `FROM` | таблица: `FROM movies` | класс: `FROM Movie` |
| Что в `SELECT` | столбцы: `SELECT title, year` | свойства: `SELECT m.title, m.year` или объект: `SELECT m FROM Movie m` |
| Имена | физические имена в БД | имена **классов и полей** Java |
| Регистр | зависит от СУБД | классы и поля **регистрозависимы** (как в Java) |
| Возврат | строки `ResultSet` | объекты `Movie`, `List<Movie>` |
| База | привязан к диалекту СУБД | **независим от СУБД** — Hibernate переведёт в нужный диалект |

Пример:
```java
// SQL: SELECT * FROM movies WHERE year > 2000
// HQL: FROM Movie WHERE year > 2000          -- возвращает List<Movie>
//      SELECT m FROM Movie m WHERE m.year > 2000   -- эквивалент
```

HQL подходит, когда мы мыслим **в терминах объектной модели**, а не таблиц.

## 2. Когда предпочтительнее Criteria API вместо HQL?

**Criteria API** — это типобезопасный программный конструктор запросов на Java. Предпочтительнее, когда:

- **Запрос собирается динамически** из условий, которых может не быть. Через HQL пришлось бы конкатенировать строку с риском ошибиться:
  ```java
  // Plain HQL — некрасиво и легко допустить ошибку
  String hql = "FROM Movie WHERE 1=1"
      + (filterByGenre != null ? " AND genre = :genre" : "")
      + (filterByYear  != null ? " AND year = :year"   : "");
  ```
  В Criteria API мы программно добавляем нужные `Predicate`:
  ```java
  List<Predicate> conditions = new ArrayList<>();
  if (filterByGenre != null) conditions.add(cb.equal(root.get("genre"), filterByGenre));
  if (filterByYear  != null) conditions.add(cb.equal(root.get("year"),  filterByYear));
  cq.where(conditions.toArray(new Predicate[0]));
  ```
- **Нужна типобезопасность** — опечатка в имени поля HQL обнаружится только в runtime, в Criteria API — компилятор подскажет (особенно с Metamodel и `Movie_.title` вместо `"title"`).
- **Сложные запросы с подзапросами и join-ами**, которые удобнее собирать по частям.

HQL же выигрывает в **читаемости** для статических запросов: одна строка против десятка вызовов конструктора.

## 3. Что такое сессия (`Session`) в Hibernate?

`Session` — это **рабочая единица взаимодействия с базой**. Концептуально близка к `Connection` в JDBC, но даёт больше:

- **Кеш первого уровня** (1L cache) — внутри одной сессии Hibernate помнит уже загруженные объекты. Повторный `session.get(Movie.class, 1)` не пойдёт в БД — вернётся тот же объект из памяти.
- **Управляемые (managed) объекты.** Если объект загружен через сессию, любые изменения его полей **автоматически** улетят в БД при `commit()` (dirty checking). Не нужно вызывать `update()` руками.
- **Транзакционная граница.** Обычно одна сессия = одна транзакция (один `beginTransaction()` → `commit()`/`rollback()`).
- **Прокси для ленивой загрузки.** Связанные объекты подгружаются по требованию через прокси, привязанные к открытой сессии.

Жизненный цикл:
```java
try (Session session = sf.openSession()) {  // открытие
    Transaction tx = session.beginTransaction();
    // ... операции
    tx.commit();
}  // автоматическое закрытие (try-with-resources)
```

После `session.close()` все управляемые объекты переходят в состояние **detached** — изменения в них больше не отслеживаются.
