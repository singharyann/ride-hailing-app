package com.ridewithease.controller;

import com.google.gson.Gson;
import com.ridewithease.model.*;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.List;

@WebServlet(
        urlPatterns = "/api/auth/*",
        loadOnStartup = 1
)
public class AuthServlet extends HttpServlet {

    private static EntityManagerFactory emf;
    private final Gson gson = new Gson();

    private static final String SECRET =
            "ridewithease-super-secret-key-1234567890123456";

    public static final Key KEY =
            Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

    @Override
    public void init() {
        emf = Persistence.createEntityManagerFactory("rideEasePU");
        System.out.println("AuthServlet initialized");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        String path = req.getPathInfo();
        resp.setContentType("application/json");

        EntityManager em = emf.createEntityManager();

        try {
            AuthRequest data = gson.fromJson(req.getReader(), AuthRequest.class);

            if ("/register".equals(path)) {

                em.getTransaction().begin();

                User user;
                if ("DRIVER".equalsIgnoreCase(data.role)) {
                    Vehicle v = new Vehicle(
                            data.make,
                            data.model,
                            data.plate,
                            data.color,
                            data.year
                    );
                    user = new Driver(
                            data.fullName,
                            data.email,
                            data.phone,
                            data.password,
                            data.license,
                            v
                    );
                } else {
                    user = new Customer(
                            data.fullName,
                            data.email,
                            data.phone,
                            data.password
                    );
                }

                em.persist(user);
                em.getTransaction().commit();

                resp.getWriter().write(gson.toJson(user));
                return;
            }

            if ("/login".equals(path)) {

                List<User> users = em.createQuery(
                                "SELECT u FROM User u WHERE u.email = :e AND u.password = :p",
                                User.class
                        )
                        .setParameter("e", data.email)
                        .setParameter("p", data.password)
                        .getResultList();

                if (users.isEmpty()) {
                    resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    return;
                }

                User u = users.get(0);

                String token = Jwts.builder()
                        .setSubject(u.getEmail())
                        .claim("role", u.getRole())
                        .setIssuedAt(new Date())
                        .setExpiration(
                                new Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000)
                        )
                        .signWith(KEY, SignatureAlgorithm.HS256)
                        .compact();

                String jsonResponse =
                        "{ \"token\": \"" + token + "\", " +
                        "\"role\": \"" + u.getRole() + "\", " +
                        "\"user\": " + gson.toJson(u) + " }";

                resp.getWriter().write(jsonResponse);
            }

        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        } finally {
            em.close();
        }
    }

    static class AuthRequest {
        String fullName;
        String email;
        String phone;
        String password;
        String role;

        String license;
        String make;
        String model;
        String plate;
        String color;
        int year;
    }
}
