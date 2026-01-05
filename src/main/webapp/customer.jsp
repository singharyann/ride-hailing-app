<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Book a Ride - RideShare</title>

    <!-- Bootstrap -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">

    <!-- Leaflet -->
    <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
    <link rel="stylesheet" href="https://unpkg.com/leaflet-routing-machine@3.2.12/dist/leaflet-routing-machine.css" />

    <!-- Font Awesome -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">

    <!-- Custom CSS -->
    <link rel="stylesheet" href="Styles/customer.css">
</head>

<body>

<!-- NAVBAR -->
<nav class="navbar custom-navbar">
    <div class="container-fluid px-4 d-flex justify-content-between align-items-center">
        <span class="navbar-brand text-white">RideShare</span>

        <div class="d-flex align-items-center">
            <a href="profile.jsp" class="text-white me-3 text-decoration-none">
                <i class="fa-solid fa-user-circle fa-lg"></i>
                <span id="userName" class="ms-1 fw-semibold"></span>
            </a>
            <button onclick="logout()" class="btn btn-outline-light btn-sm">
                Logout
            </button>
        </div>
    </div>
</nav>


<!-- MAIN CONTENT -->
<div class="container-fluid main-content">
    <div class="row g-4">

        <!-- MAP (LEFT) -->
        <div class="col-lg-8">
            <div id="map" class="map-card"></div>
        </div>

        <!-- BOOKING PANEL (RIGHT) -->
        <div class="col-lg-4">
            <div class="card booking-card p-4">

                <h5 class="fw-bold mb-3 text-success">Plan your journey</h5>

                <div class="mb-3 search-container">
                    <label class="form-label small fw-bold text-muted">PICKUP</label>
                    <input type="text" id="pickup_input" class="form-control" placeholder="Search pickup location..." autocomplete="off">
                    <div id="pickup-list" class="search-results d-none"></div>
                </div>

                <div class="mb-3 search-container">
                    <label class="form-label small fw-bold text-muted">DROP</label>
                    <input type="text" id="drop_input" class="form-control" placeholder="Search drop location..." autocomplete="off">
                    <div id="drop-list" class="search-results d-none"></div>
                </div>

                <input type="hidden" id="p_lat"><input type="hidden" id="p_lng">
                <input type="hidden" id="d_lat"><input type="hidden" id="d_lng">

                <button id="btnRoute"
                        onclick="calculateRoute()"
                        class="btn btn-success w-100 py-2 fw-bold">
                    See Route & Fares
                </button>

                <div id="statusAlert" class="alert alert-info mt-3 d-none">
                    Looking for drivers...
                    <div class="spinner-border spinner-border-sm float-end"></div>
                </div>

                <!-- DRIVER INFO -->
                <div id="driverInfo" class="card driver-card d-none mt-3">
                    <div class="card-body">
                        <h6 class="fw-bold text-success">🚖 Driver Assigned</h6>

                        <div class="alert alert-warning text-center fw-bold fs-4 mt-2">
                            PIN: <span id="rideOtp">----</span>
                        </div>

                        <h4 id="dName" class="fw-bold">...</h4>
                        <div id="dRating" class="badge bg-warning text-dark d-none"></div>

                        <div class="d-flex justify-content-between align-items-center mt-2">
                            <div>
                                <div id="dCar" class="fw-bold"></div>
                                <div id="dPlate" class="badge bg-dark"></div>
                            </div>
                            <a id="dPhone" href="#" class="btn btn-sm btn-outline-success">📞 Call</a>
                        </div>

                        <div class="alert alert-warning text-center small mt-3" id="rideStatusText">
                            Arriving soon...
                        </div>
                    </div>
                </div>

                <!-- FARE OPTIONS -->
                <div id="fare-options" class="mt-3 d-none">
                    <hr>
                    <div class="d-flex justify-content-between mb-2">
                        <span class="text-muted">Total Distance</span>
                        <span class="fw-bold"><span id="dist-display">0</span> km</span>
                    </div>

                    <div class="list-group">
                        <button class="list-group-item d-flex justify-content-between" onclick="selectRide('AUTO', 10)">
                            🛺 Auto <span class="badge bg-success" id="price-auto">₹0</span>
                        </button>
                        <button class="list-group-item d-flex justify-content-between" onclick="selectRide('MINI', 15)">
                            🚗 Mini <span class="badge bg-success" id="price-mini">₹0</span>
                        </button>
                        <button class="list-group-item d-flex justify-content-between" onclick="selectRide('PRIME', 20)">
                            🚙 SUV Prime <span class="badge bg-success" id="price-prime">₹0</span>
                        </button>
                    </div>
                </div>

            </div>
        </div>
    </div>
</div>

<!-- MODALS (unchanged logic) -->
<div id="paymentModal" class="modal-overlay d-none">...</div>
<div id="ratingModal" class="modal-overlay d-none">...</div>

<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
<script src="https://unpkg.com/leaflet-routing-machine@3.2.12/dist/leaflet-routing-machine.js"></script>
<script src="Scripts/customer.js"></script>
</body>
</html>
