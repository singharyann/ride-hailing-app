<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Driver Dashboard - RideShare</title>

    <!-- Bootstrap -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">

    <!-- Leaflet -->
    <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
    <link rel="stylesheet" href="https://unpkg.com/leaflet-routing-machine@3.2.12/dist/leaflet-routing-machine.css" />

    <!-- Custom CSS (MUST be last) -->
    <link rel="stylesheet" href="Styles/driver.css">
</head>

<body>

<!-- NAVBAR -->
<nav class="navbar custom-navbar" style="background: linear-gradient(90deg,#2f6f4e,#3a8f66);">
    <div class="container-fluid px-4 d-flex justify-content-between align-items-center">
        <span class="navbar-brand" style="color:white;font-weight:600;">RideShare</span>
        

        <div class="d-flex align-items-center">
            <span id="driverName" class="me-3 text-warning fw-semibold"></span>
            <button onclick="logout()" class="btn btn-outline-light btn-sm">
                Logout
            </button>
        </div>
    </div>
</nav>

<!-- MAIN CONTENT -->
<div class="container-fluid main-content">

    <!-- ACTIVE RIDE PANEL -->
    <div id="activeRidePanel" class="card active-ride-card p-4 mb-4 d-none">
        <h4 class="text-success border-bottom pb-2 mb-3">🟢 Current Ride</h4>

        <div class="row">
            <div class="col-md-8">
                <h5 id="arUser" class="fw-bold"></h5>
                <p><strong>Pickup:</strong> <span id="arPick"></span></p>
                <p><strong>Drop:</strong> <span id="arDrop"></span></p>
                <p><strong>Fare:</strong> ₹<span id="arFare"></span></p>
            </div>

            <div class="col-md-4 d-flex align-items-center">
                <div id="rideControls" class="w-100">
                    <button id="btnStart"
                            onclick="openOtpModal()"
                            class="btn btn-success w-100 py-3 fw-bold mb-2">
                        Start Trip
                    </button>

                    <button id="btnComplete"
                            onclick="updateStatus('COMPLETED')"
                            class="btn btn-primary w-100 py-3 fw-bold d-none">
                        Complete Trip
                    </button>
                </div>
            </div>
        </div>
    </div>

    <!-- AVAILABLE REQUESTS -->
    <div id="availableRidesSection">
        <div class="d-flex justify-content-between align-items-center mb-3">
            <h4 class="fw-bold text-success">Available Requests</h4>
            <button onclick="loadRides()" class="btn btn-outline-success btn-sm">
                🔄 Refresh
            </button>
        </div>

        <div id="rides-list" class="row"></div>
        <div id="no-rides-msg" class="alert alert-secondary d-none">
            No new ride requests currently.
        </div>
    </div>
</div>

<!-- RIDE REQUEST MODAL -->
<div class="modal fade text-dark" id="rideModal">
    <div class="modal-dialog modal-lg modal-dialog-centered">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title">New Ride Request</h5>
            </div>

            <div class="modal-body">
                <div class="row">
                    <div class="col-md-5">
                        <p><strong>Customer:</strong> <span id="mUser"></span></p>
                        <p><strong>From:</strong> <span id="mPick"></span></p>
                        <p><strong>To:</strong> <span id="mDrop"></span></p>
                        <h4 class="text-success mt-3">
                            Earnings: ₹<span id="mFare"></span>
                        </h4>
                    </div>

                    <div class="col-md-7">
                        <div id="driverMap"></div>
                    </div>
                </div>

                <button onclick="acceptRide()"
                        class="btn btn-success w-100 mt-3 py-2 fw-bold">
                    ACCEPT RIDE
                </button>
            </div>
        </div>
    </div>
</div>

<!-- OTP MODAL -->
<div id="otpModal" class="modal-overlay d-none">
    <div class="card p-4 shadow-lg text-dark otp-card">
        <h4 class="text-center mb-3">Enter Ride OTP</h4>
        <p class="text-center small text-muted">Ask the customer for the 4-digit PIN</p>

        <input type="number"
               id="otpInput"
               class="form-control text-center fs-3 mb-3"
               placeholder="0000">

        <button onclick="submitOtpAndStart()" class="btn btn-success w-100 fw-bold">
            Start Ride
        </button>

        <button onclick="document.getElementById('otpModal').classList.add('d-none')"
                class="btn btn-outline-secondary w-100 mt-2">
            Cancel
        </button>
    </div>
</div>

<!-- RATING MODAL -->
<div id="ratingModal" class="modal-overlay d-none">
    <div class="card p-4 shadow-lg text-dark rating-card">
        <h4 class="text-center">Rate Passenger</h4>
        <p class="text-center text-muted">How was the ride?</p>

        <select id="rateScore" class="form-select mb-3">
            <option value="5">⭐⭐⭐⭐⭐ (Excellent)</option>
            <option value="4">⭐⭐⭐⭐ (Good)</option>
            <option value="3">⭐⭐⭐ (Average)</option>
            <option value="2">⭐⭐ (Poor)</option>
            <option value="1">⭐ (Terrible)</option>
        </select>

        <textarea id="rateComment"
                  class="form-control mb-3"
                  placeholder="Any comments?"></textarea>

        <button onclick="submitRating()" class="btn btn-primary w-100">
            Submit Rating
        </button>
    </div>
</div>

<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
<script src="https://unpkg.com/leaflet-routing-machine@3.2.12/dist/leaflet-routing-machine.js"></script>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
<script src="Scripts/driver.js"></script>
</body>
</html>
