package com.ridewithease.controller;

import com.google.gson.Gson;
import com.ridewithease.model.*;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import javax.persistence.Query;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Date;

@WebServlet("/api/rides/*")
public class RideServlet extends HttpServlet {

    private static EntityManagerFactory emf;

    private final Gson gson = new Gson();

    // ================= GET =================
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        resp.setContentType("application/json");
        String path = req.getPathInfo();
        EntityManager em = emf.createEntityManager();

        try {
            if ("/available".equals(path)) {

                List<Ride> rides = em.createQuery(
                        "SELECT r FROM Ride r JOIN FETCH r.customer WHERE r.status = 'REQUESTED'",
                        Ride.class
                ).getResultList();

                for (Ride r : rides) {
                    if (r.getCustomer() != null) {
                        r.getCustomer().setAverageRating(
                                getAvgRating(em, r.getCustomer().getId())
                        );
                    }
                    r.setOtp(null);
                }

                resp.getWriter().write(gson.toJson(rides));

            } else if ("/calculate".equals(path)) {

                double dist = Double.parseDouble(req.getParameter("distance"));
                double fare = dist * 10.0;
                resp.getWriter().write("{\"fare\":" + fare + "}");

            } else if ("/status".equals(path)) {

                Long id = Long.parseLong(req.getParameter("id"));
                Ride ride = em.find(Ride.class, id);

                if (ride != null) {
                    if (ride.getDriver() != null) {
                        ride.getDriver().setAverageRating(
                                getAvgRating(em, ride.getDriver().getId())
                        );
                    }
                    resp.getWriter().write(gson.toJson(ride));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    resp.getWriter().write("{\"error\":\"Ride not found\"}");
                }
            }
        } finally {
            em.close();
        }
    }

    // ================= POST =================
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        resp.setContentType("application/json");
        String path = req.getPathInfo();
        EntityManager em = emf.createEntityManager();

        try {
            RideRequest data = gson.fromJson(req.getReader(), RideRequest.class);
            em.getTransaction().begin();

            if ("/book".equals(path)) {

                Customer customer = em.find(Customer.class, data.customerId);
                if (customer == null) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    resp.getWriter().write("{\"error\":\"Customer not found\"}");
                    return;
                }

                Ride ride = new Ride(
                        customer,
                        data.pickup, data.drop,
                        data.pickupLat, data.pickupLng,
                        data.dropLat, data.dropLng,
                        data.distance, data.fare, data.duration
                );

                em.persist(ride);
                em.getTransaction().commit();
                resp.getWriter().write(gson.toJson(ride));

            } else if ("/accept".equals(path)) {

                Ride ride = em.find(Ride.class, data.rideId);
                Driver driver = em.find(Driver.class, data.driverId);

                if (ride != null && driver != null) {
                    ride.setDriver(driver);
                    ride.setStatus("ACCEPTED");
                    driver.setAvailable(false);
                    em.getTransaction().commit();
                    resp.getWriter().write(gson.toJson(ride));
                } else {
                    em.getTransaction().rollback();
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    resp.getWriter().write("{\"error\":\"Ride or Driver not found\"}");
                }

            } else if ("/updateStatus".equals(path)) {

                Ride ride = em.find(Ride.class, data.rideId);
                if (ride == null) {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                if ("ONGOING".equals(data.status)) {
                    if (data.otp == null || !data.otp.equals(ride.getOtp())) {
                        em.getTransaction().rollback();
                        resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        resp.getWriter().write("{\"error\":\"Invalid OTP\"}");
                        return;
                    }
                    ride.setStartTime(new Date());
                }

                if ("COMPLETED".equals(data.status)) {
                    ride.setEndTime(new Date());
                    if (ride.getDriver() != null) {
                        ride.getDriver().setAvailable(true);
                    }
                }

                ride.setStatus(data.status);
                em.getTransaction().commit();
                resp.getWriter().write(gson.toJson(ride));
            }

        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"" + e.getMessage() + "\"}");
        } finally {
            em.close();
        }
    }

    private double getAvgRating(EntityManager em, Long userId) {
        try {
            Double avg = em.createQuery(
                            "SELECT AVG(r.score) FROM Rating r WHERE r.givenTo = :uid",
                            Double.class)
                    .setParameter("uid", userId)
                    .getSingleResult();

            return avg != null ? Math.round(avg * 10.0) / 10.0 : 0.0;
        } catch (Exception e) {
            return 0.0;
        }
    }

    // ================= DTO =================
    static class RideRequest {
        Long customerId;
        Long driverId;
        Long rideId;

        String pickup;
        String drop;
        String duration;
        String status;
        String otp;

        double distance;
        double fare;
        double pickupLat;
        double pickupLng;
        double dropLat;
        double dropLng;
    }
}
