package com.movies.extras;

import com.movies.orm.Movie;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.List;

public class AggregationDemo {

    private static SessionFactory buildSessionFactory() {
        return new Configuration()
                .configure("hibernate.cfg.xml")
                .buildSessionFactory();
    }

    static void saveMovies(SessionFactory sf) {
        try (Session session = sf.openSession()) {
            Transaction tx = session.beginTransaction();

            session.persist(new Movie("Матрица",         "Фантастика", 1999));
            session.persist(new Movie("Начало",          "Фантастика", 2010));
            session.persist(new Movie("Тёмный рыцарь",   "Боевик",     2008));
            session.persist(new Movie("Паразиты",        "Триллер",    2019));
            session.persist(new Movie("Интерстеллар",    "Фантастика", 2014));
            session.persist(new Movie("Джокер",          "Триллер",    2019));
            session.persist(new Movie("Хатико",          "Драма",      2009));

            tx.commit();
        }
    }

    static void runAggregationQueries(SessionFactory sf) {
        try (Session session = sf.openSession()) {

            System.out.println("=== Количество фильмов по жанрам ===");
            List<Object[]> byGenre = session.createQuery(
                    "SELECT genre, COUNT(*) FROM Movie GROUP BY genre", Object[].class).list();
            byGenre.forEach(row -> System.out.println("  " + row[0] + ": " + row[1]));

            System.out.println("\n=== Средний год выхода ===");
            Double avgYear = session.createQuery(
                    "SELECT AVG(year) FROM Movie", Double.class).uniqueResult();
            System.out.printf("  Средний год: %.1f%n", avgYear);

            System.out.println("\n=== Новейший фильм каждого жанра ===");
            List<Object[]> newestByGenre = session.createQuery(
                    "SELECT genre, MAX(year) FROM Movie GROUP BY genre", Object[].class).list();
            newestByGenre.forEach(row -> System.out.println("  " + row[0] + ": " + row[1]));

            System.out.println("\n=== Самый старый и самый новый фильм во всей таблице ===");
            Object[] minMax = session.createQuery(
                    "SELECT MIN(year), MAX(year) FROM Movie", Object[].class).uniqueResult();
            System.out.println("  MIN(year) = " + minMax[0] + ", MAX(year) = " + minMax[1]);

            System.out.println("\n=== Всего фильмов ===");
            Long total = session.createQuery(
                    "SELECT COUNT(m) FROM Movie m", Long.class).uniqueResult();
            System.out.println("  COUNT = " + total);
        }
    }

    public static void main(String[] args) {
        try (SessionFactory sf = buildSessionFactory()) {
            saveMovies(sf);
            runAggregationQueries(sf);
        }
    }
}
