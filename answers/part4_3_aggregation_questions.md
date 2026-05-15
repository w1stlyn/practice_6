# Задание 4.3: Вопросы по агрегации

## 1. Что возвращает `createQuery` с `SELECT genre, COUNT(*)`?

Запрос вида:
```java
List<Object[]> byGenre = session.createQuery(
    "SELECT genre, COUNT(*) FROM Movie GROUP BY genre", Object[].class).list();
```

возвращает **`List<Object[]>`**, где каждый `Object[]` — это одна строка результата с двумя элементами:

- `row[0]` — значение `genre` (String)
- `row[1]` — значение `COUNT(*)` (Long)

Так получается, потому что мы выбираем **не объект Entity, а несколько разнотипных скалярных полей**. Hibernate не знает, в какой класс их завернуть, поэтому возвращает «общий» массив `Object[]`.

### Альтернативы

1. **DTO-проекция через `SELECT new`** — типобезопасный и читаемый вариант:
   ```java
   class GenreStat {
       String genre; Long count;
       public GenreStat(String genre, Long count) { ... }
   }
   List<GenreStat> stats = session.createQuery(
       "SELECT new com.movies.GenreStat(m.genre, COUNT(m)) FROM Movie m GROUP BY m.genre",
       GenreStat.class).list();
   ```
2. **Tuple API** (JPA) — возвращает `List<Tuple>`, доступ по индексу или имени алиаса.
3. **Java records** (Java 16+) — можно использовать в `SELECT new`.

## 2. Чем `uniqueResult()` отличается от `.list()`?

| Метод | Возвращает | Когда использовать |
|-------|-----------|--------------------|
| `.list()` | `List<T>` — может быть 0, 1 или много элементов | когда ожидаем коллекцию: список фильмов, статистика по жанрам, и т.д. |
| `.uniqueResult()` | `T` — один объект (или `null`, если ничего не найдено) | когда ожидаем **ровно один** результат: агрегатные функции `COUNT`, `AVG`, `MAX`, или поиск по уникальному ключу |

### Поведение `uniqueResult()`

- **0 результатов** → возвращает `null`
- **1 результат** → возвращает его
- **>1 результата** → выбрасывает `org.hibernate.NonUniqueResultException`

Пример:
```java
// AVG возвращает одну скалярную строку — uniqueResult() идеален
Double avgYear = session.createQuery("SELECT AVG(year) FROM Movie", Double.class).uniqueResult();

// COUNT тоже — одна строка
Long total = session.createQuery("SELECT COUNT(m) FROM Movie m", Long.class).uniqueResult();

// А вот так — упадёт, если в БД больше одного фильма:
Movie m = session.createQuery("FROM Movie", Movie.class).uniqueResult();  // ❌ NonUniqueResultException
```

### Альтернатива — `getSingleResult()` (стандарт JPA)
- В отличие от Hibernate-овского `uniqueResult()`, JPA-метод `getSingleResult()` при отсутствии результата выбрасывает `NoResultException` (не `null`). Это удобно, если хочется явно обрабатывать «не нашли».
