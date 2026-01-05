<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>RideShare</title>

    <!-- Bootstrap -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">

    <!-- Google Font -->
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;600&display=swap" rel="stylesheet">

    <!-- Custom CSS -->
    <link rel="stylesheet" href="Styles/index.css">
</head>

<body>

<!-- NAVBAR -->
<nav class="navbar custom-navbar">
    <div class="container">
        <span class="navbar-brand mb-0 h1 text-white">RideShare</span>
    </div>
</nav>

<!-- MAIN CONTENT -->
<div class="main-container">

    <div class="text-center mb-4">
        <h2 class="welcome-text">Choose Your Role</h2>
        <p class="subtitle-text">How would you like to continue?</p>
    </div>

    <div class="d-flex justify-content-center gap-4 flex-wrap">

        <div class="role-card passenger-card"
             onclick="selectRole('CUSTOMER')">
            <h3>Book a Ride</h3>
            <p>For Passengers</p>
        </div>

        <div class="role-card driver-card"
             onclick="selectRole('DRIVER')">
            <h3>Driver</h3>
            <p>For Captains</p>
        </div>

    </div>
</div>

<script src="Scripts/index.js"></script>
</body>
</html>
