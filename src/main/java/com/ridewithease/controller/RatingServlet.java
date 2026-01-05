package com.ridewithease.controller;

import com.google.gson.Gson;
import com.ridewithease.model.*;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/api/ratings")
public class RatingServlet extends HttpServlet {

    private static EntityManagerFactory emf;


    private final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        resp.setContentType("application/json");
        EntityManager em = emf.createEntityManager();

        try {
            RatingRequest data =
                    gson.fromJson(req.getReader(), RatingRequest.class);

            em.getTransaction().begin();

            Ride ride = em.find(Ride.class, data.rideId);
            if (ride == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"error\":\"Ride not found\"}");
                return;
            }

            Rating rating = new Rating(
                    ride,
                    data.givenBy,
                    data.givenTo,
                    data.score,
                    data.comment
            );

            em.persist(rating);
            em.getTransaction().commit();

            resp.getWriter().write("{\"status\":\"success\"}");

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"Rating failed\"}");
        } finally {
            em.close();
        }
    }

    // ================= DTO =================
    static class RatingRequest {
        Long rideId;
        Long givenBy;
        Long givenTo;
        int score;
        String comment;
    }
}
