package com.movies.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DAOTest {

    private static final String URL = "jdbc:h2:mem:movietest;DB_CLOSE_DELAY=-1;NON_KEYWORDS=YEAR";
    private static final String USER = "sa";
    private static final String PASS = "";

    public static void main(String[] args) throws SQLException {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            MovieDAO dao = new MovieDAOImpl(conn);

            dao.dropTable();
            dao.createTable();

            dao.insert(new Movie("Матрица", "Фантастика", 1999));
            dao.insert(new Movie("Начало", "Фантастика", 2010));
            dao.insert(new Movie("Лев", "Драма", 2016));
            Movie joker = new Movie("Джокер", "Триллер", 2019);
            dao.insert(joker);
            System.out.println("Сгенерированный id для Джокера: " + joker.getId());

            dao.updateTitle(1, "Матрица: Перезагрузка");
            System.out.println("Обновлён фильм id=1");

            dao.delete(2);
            System.out.println("Удалён фильм id=2");

            System.out.println("\n=== Все фильмы ===");
            dao.findAll().forEach(System.out::println);

            System.out.println("\n=== findById(3) ===");
            dao.findById(3).ifPresentOrElse(
                    System.out::println,
                    () -> System.out.println("Не найдено"));

            System.out.println("\n=== findById(999) ===");
            dao.findById(999).ifPresentOrElse(
                    System.out::println,
                    () -> System.out.println("Не найдено"));

            System.out.println("\n=== findByGenre(Триллер) ===");
            dao.findByGenre("Триллер").forEach(System.out::println);

            System.out.println("\n=== findByYear(2019) ===");
            dao.findByYear(2019).forEach(System.out::println);

            System.out.println("\n=== findByTitle('матрица') ===");
            dao.findByTitle("матрица").forEach(System.out::println);
        }
    }
}
