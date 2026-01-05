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
import java.util.Date;

@WebServlet("/api/payments")
public class PaymentServlet extends HttpServlet {

    private static EntityManagerFactory emf;

    @Override
    public void init() {
        try {
            emf = Persistence.createEntityManagerFactory("rideEasePU");
        } catch (Exception e) {
            System.err.println("❌ PaymentServlet Hibernate init failed");
            e.printStackTrace();
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {

        EntityManager em = emf.createEntityManager();
        resp.setContentType("application/json");

        try {
            em.getTransaction().begin();

            PayRequest reqData =
                    new Gson().fromJson(req.getReader(), PayRequest.class);

            Ride ride = em.find(Ride.class, reqData.rideId);
            if (ride == null) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write("{\"error\":\"Ride not found\"}");
                return;
            }

            Customer customer = ride.getCustomer();

            // ---------------- Coupons ----------------
            double couponDiscount = 0;
            String selectedCoupon =
                    reqData.coupon != null ? reqData.coupon : "none";

            switch (selectedCoupon) {
                case "newrider":
                    if (customer.getCompletedRides() == 0 &&
                        !customer.isUsedNewRider()) {
                        couponDiscount = 50;
                        customer.setUsedNewRider(true);
                    }
                    break;

                case "10rides":
                    if (customer.getCompletedRides() >= 10 &&
                        !customer.isUsedTenRides()) {
                        couponDiscount = 50;
                        customer.setUsedTenRides(true);
                    }
                    break;

                case "50rides":
                    if (customer.getCompletedRides() >= 50 &&
                        !customer.isUsedFiftyRides()) {
                        couponDiscount = 70;
                        customer.setUsedFiftyRides(true);
                    }
                    break;
            }

            // ---------------- Loyalty points ----------------
            int points = customer.getLoyaltyPoints();
            int discountPoints = (points / 100) * 100;
            double loyaltyDiscount = discountPoints / 10.0;

            customer.setLoyaltyPoints(points - discountPoints);

            double finalAmount =
                    ride.getFare() - couponDiscount - loyaltyDiscount;
            if (finalAmount < 0) finalAmount = 0;

            int pointsEarned = (int) (finalAmount / 10.0);
            customer.setLoyaltyPoints(
                    customer.getLoyaltyPoints() + pointsEarned
            );

            customer.setCompletedRides(
                    customer.getCompletedRides() + 1
            );

            // ---------------- Ride completion ----------------
            ride.setStatus("COMPLETED");
            ride.setEndTime(new Date());

            if (ride.getDriver() != null) {
                ride.getDriver().setAvailable(true);
            }

            // ---------------- Clear old payment ----------------
            Query q = em.createQuery(
                    "DELETE FROM Payment p WHERE p.ride = :r");
            q.setParameter("r", ride);
            q.executeUpdate();

            // ---------------- Save payment ----------------
            Payment payment =
                    new Payment(ride, finalAmount, reqData.method);
            em.persist(payment);

            em.getTransaction().commit();

            resp.getWriter().write(
                    "{\"success\":true,\"loyaltyPoints\":" +
                            customer.getLoyaltyPoints() + "}"
            );

        } catch (Exception e) {
            if (em.getTransaction().isActive())
                em.getTransaction().rollback();

            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write("{\"error\":\"Payment failed\"}");
        } finally {
            em.close();
        }
    }

    static class PayRequest {
        Long rideId;
        double amount;
        String method;
        String coupon;
    }
}
