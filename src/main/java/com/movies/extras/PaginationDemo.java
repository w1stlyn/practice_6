package com.movies.extras;

import com.movies.orm.Movie;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.List;

public class PaginationDemo {

    private static SessionFactory buildSessionFactory() {
        return new Configuration()
                .configure("hibernate.cfg.xml")
                .buildSessionFactory();
    }

    static void saveMovies(SessionFactory sf) {
        try (Session session = sf.openSession()) {
            Transaction tx = session.beginTransaction();

            String[][] data = {
                    {"Матрица",              "Фантастика", "1999"},
                    {"Начало",                "Фантастика", "2010"},
                    {"Тёмный рыцарь",         "Боевик",     "2008"},
                    {"Паразиты",              "Триллер",    "2019"},
                    {"Интерстеллар",          "Фантастика", "2014"},
                    {"Лев",                   "Драма",      "2016"},
                    {"Джокер",                "Триллер",    "2019"},
                    {"Хатико",                "Драма",      "2009"},
                    {"Властелин колец",       "Фэнтези",    "2001"},
            };
            for (String[] row : data) {
                session.persist(new Movie(row[0], row[1], Integer.parseInt(row[2])));
            }

            tx.commit();
        }
    }

    /**
     * Получает страницу фильмов. pageNumber начинается с 1.
     */
    static List<Movie> findPage(SessionFactory sf, int pageNumber, int pageSize) {
        try (Session session = sf.openSession()) {
            return session.createQuery("FROM Movie ORDER BY id", Movie.class)
                    .setFirstResult((pageNumber - 1) * pageSize)
                    .setMaxResults(pageSize)
                    .list();
        }
    }

    public static void main(String[] args) {
        try (SessionFactory sf = buildSessionFactory()) {
            saveMovies(sf);

            int pageSize = 3;
            for (int page = 1; page <= 3; page++) {
                System.out.println("\n=== Страница " + page + " (по " + pageSize + " фильмов) ===");
                List<Movie> pageContent = findPage(sf, page, pageSize);
                if (pageContent.isEmpty()) {
                    System.out.println("  (пусто)");
                } else {
                    pageContent.forEach(System.out::println);
                }
            }
        }
    }
}
