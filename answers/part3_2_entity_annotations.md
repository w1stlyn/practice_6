# Задание 3.2: Аннотации Entity-класса

## Назначение аннотаций

| Аннотация | Что делает |
|-----------|-----------|
| `@Entity` | Помечает класс как **сущность JPA** — Hibernate начнёт отображать его на таблицу БД. Без неё класс — обычный POJO, и Hibernate не «увидит» его в `mapping`. |
| `@Table(name = "movies")` | Указывает имя таблицы в БД. Без неё имя берётся из имени класса (`Movie` → таблица `movie` / `Movie`, регистр зависит от диалекта). Полезно, когда хочется единообразное имя или таблица уже существует под другим названием. |
| `@Id` | Помечает поле как **первичный ключ**. Должно быть **ровно одно** `@Id` (или составной — `@EmbeddedId`). Без `@Id` Hibernate выкинет `org.hibernate.AnnotationException` при старте — он не знает, по чему идентифицировать запись. |
| `@GeneratedValue(strategy = GenerationType.IDENTITY)` | Значение `id` **генерируется автоматически** на стороне БД через `AUTO_INCREMENT` (для H2/MySQL — IDENTITY). Альтернативы: `SEQUENCE` (PostgreSQL/Oracle), `TABLE`, `AUTO` (Hibernate выбирает сам). |
| `@Column(name="title", nullable=false, length=200)` | Тонкая настройка колонки: имя в БД, NOT NULL, длина для VARCHAR. Используется при генерации DDL (`hbm2ddl.auto = create`) и для валидации перед `INSERT`. |

## Что произойдёт, если убрать `@Column(nullable = false)` у `title`

### На уровне базы данных
- Hibernate при создании таблицы (`hbm2ddl.auto = create`) сгенерит DDL **без ограничения NOT NULL**:
  ```sql
  -- было:
  CREATE TABLE movies (..., title VARCHAR(200) NOT NULL, ...);
  -- станет:
  CREATE TABLE movies (..., title VARCHAR(200), ...);
  ```
- В таблицу можно будет вставлять записи с `title = NULL`.

### На уровне кода
- Hibernate **перестанет валидировать** значение перед вставкой. До этого, если у нас был включён валидатор (Bean Validation `@NotNull`), Hibernate выбрасывал бы исключение ещё до отправки запроса.
- При работе с уже существующей таблицей с NOT NULL — будет ошибка от СУБД при `INSERT` (`org.h2.jdbc.JdbcSQLIntegrityConstraintViolationException`).

### Важный нюанс
`@Column(nullable = false)` **сама по себе не является валидацией** — она лишь подсказка для генератора DDL. Если БД уже создана, изменение этой аннотации никак не повлияет на схему — это просто метаинформация для будущей генерации. Для прикладной валидации используется аннотация **`@NotNull` из Bean Validation** (jakarta.validation).
