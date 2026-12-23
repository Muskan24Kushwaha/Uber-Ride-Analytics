
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Uber Ride Analytics</title>

    <style>
        body {
            font-family: Arial, sans-serif;
            background: #f4f7f6;
            margin: 0;
            padding: 40px;
        }

        h1 { color: #16803d; }

        .card {
            background: white;
            padding: 25px;
            border-radius: 12px;
            max-width: 300px;
            box-shadow: 0 3px 12px #00000015;
            margin-bottom: 30px;
        }

        .number {
            font-size: 38px;
            font-weight: bold;
            color: #16803d;
        }

        .chart-container {
            background: white;
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 3px 12px #00000015;
            margin-top: 25px;
        }

        .chart-container h2 {
            color: #16803d;
            margin-top: 0;
        }

        iframe {
            width: 100%;
            height: 500px;
            border: none;
        }

        .kpi-container {
            display: flex;
            flex-wrap: wrap;
            gap: 25px;
            margin-bottom: 30px;
        }

        .kpi-container .card {
            flex: 1;
            min-width: 220px;
            max-width: 350px;
            margin-bottom: 0;
        }

        input[type="date"] {
            padding: 10px;
            margin: 10px;
            border: 1px solid #ccc;
            border-radius: 6px;
            font-size: 15px;
        }

        button {
            background: #16803d;
            color: white;
            padding: 11px 20px;
            border: none;
            border-radius: 6px;
            cursor: pointer;
            font-size: 15px;
        }

        button:hover { background: #11632f; }

        form a {
            margin-left: 15px;
            color: #16803d;
        }

        .date-info {
            color: #555;
            margin-top: 18px;
        }

        .error-message {
            color: red;
            font-weight: bold;
        }

        .chart-image {
            width: 100%;
            height: auto;
        }
    </style>
</head>

<body>

    <h1>Uber Ride Analytics</h1>

    <!-- Date Filter -->
    <div class="chart-container">
        <h2>Filter Ride Analysis</h2>

        <form action="${pageContext.request.contextPath}/dashboard"
              method="get">

            <label>Start Date:</label>
            <input type="date"
                   name="startDate"
                   value="${startDate}"
                   required>

            <label>End Date:</label>
            <input type="date"
                   name="endDate"
                   value="${endDate}"
                   required>

            <button type="submit">Apply Filter</button>

            <a href="${pageContext.request.contextPath}/dashboard">
                Reset
            </a>
        </form>

        <p class="date-info">
            <strong>Available Data:</strong>
            ${minDate} to ${maxDate}
        </p>

        <% if (request.getAttribute("errorMessage") != null) { %>
            <p class="error-message">
                ${errorMessage}
            </p>
        <% } %>
    </div>

    <!-- KPI Cards -->
    <div class="kpi-container">

        <div class="card">
            <h3>Total Uber Rides</h3>
            <div class="number">${totalRides}</div>
        </div>

        <div class="card">
            <h3>Average Ride Distance</h3>
            <div class="number">${averageMiles}</div>
            <p>Miles per ride</p>
        </div>

        <div class="card">
            <h3>Business Rides</h3>
            <div class="number">${businessRides}</div>
        </div>

        <div class="card">
            <h3>Personal Rides</h3>
            <div class="number">${personalRides}</div>
        </div>

    </div>

    <!-- Ride Category Chart -->
    <div class="chart-container">
        <h2>Ride Category Analysis</h2>
        <div id="categoryChart"></div>
    </div>

    <!-- Ride Purpose Chart -->
	<div class="chart-container">
	    <h2>Ride Purpose Analysis</h2>
	    <div id="purposeChart"></div>
	</div>

    <!-- Monthly Ride Trends -->
	<div class="chart-container">
	    <h2>Monthly Ride Trends</h2>
	    <div id="monthlyChart"></div>
	</div>


    <!-- Day vs Night Analysis -->
    <div class="chart-container">
        <h2>Day vs Night Ride Analysis</h2>
        <iframe src="${pageContext.request.contextPath}/charts/day_night_chart.html"></iframe>
    </div>

    <!-- Distance Distribution -->
    <div class="chart-container">
        <h2>Ride Distance Analysis</h2>
        <img
            src="${pageContext.request.contextPath}/charts/distance_analysis.png"
            alt="Uber Ride Distance Distribution"
            class="chart-image">
    </div>

    <!-- Weekday Analysis -->
    <div class="chart-container">
        <h2>Weekday Ride Analysis</h2>
        <img
            src="${pageContext.request.contextPath}/charts/weekday_analysis.png"
            alt="Uber Rides by Weekday"
            class="chart-image">
    </div>

    <!-- Ride Activity Heatmap -->
    <div class="chart-container">
        <h2>Ride Activity Heatmap</h2>
        <img
            src="${pageContext.request.contextPath}/charts/ride_heatmap.png"
            alt="Ride Activity Heatmap"
            class="chart-image">
    </div>

    <script src="https://cdn.plot.ly/plotly-2.35.2.min.js"></script>

    <script>
        function loadCategoryChart() {

            const startDate = document.querySelector(
                'input[name="startDate"]').value;

            const endDate = document.querySelector(
                'input[name="endDate"]').value;

            const params = new URLSearchParams();

            if (startDate && endDate) {
                params.append("startDate", startDate);
                params.append("endDate", endDate);
            }

            fetch("${pageContext.request.contextPath}/categoryData?" + params)

                .then(response => {
                    if (!response.ok) {
                        throw new Error("Unable to load chart data");
                    }
                    return response.json();
                })

                .then(data => {

                    const chartData = [{
                        x: data.labels,
                        y: data.values,
                        type: "bar",

                        // Display values above bars
                        text: data.values,
                        textposition: "outside",
                        texttemplate: "%{text}",

                        marker: {
                            color: ["#16803d", "#72b58a"]
                        },

                        textfont: {
                            size: 16,
                            color: "#222"
                        },

                        cliponaxis: false
                    }];

                    const layout = {
                        title: "Business vs Personal Rides",

                        xaxis: {
                            title: "Ride Category"
                        },

                        yaxis: {
                            title: "Number of Rides",
                            rangemode: "tozero"
                        },

                        paper_bgcolor: "white",
                        plot_bgcolor: "white",

                        margin: {
                            t: 60,
                            b: 60,
                            l: 70,
                            r: 30
                        }
                    };

                    Plotly.newPlot(
                        "categoryChart",
                        chartData,
                        layout,
                        { responsive: true }
                    );
                })

                .catch(error => {
                    document.getElementById("categoryChart").innerText =
                        "Unable to load category chart.";

                    console.error(error);
                });
        }

        loadCategoryChart();
        
        function loadPurposeChart() {

            const startDate =
                document.querySelector('input[name="startDate"]').value;

            const endDate =
                document.querySelector('input[name="endDate"]').value;

            const params = new URLSearchParams();

            if (startDate && endDate) {
                params.append("startDate", startDate);
                params.append("endDate", endDate);
            }

            fetch("${pageContext.request.contextPath}/purposeData?" + params)

                .then(r => r.json())

                .then(data => {

                    Plotly.newPlot(
                        "purposeChart",
                        [{
                            x: data.values,
                            y: data.labels,
                            orientation: "h",
                            type: "bar",

                            text: data.values,
                            textposition: "outside",
                            texttemplate: "%{text}",

                            marker: {
                                color: "#16803d"
                            },

                            cliponaxis: false
                        }],
                        {
                            title: "Uber Rides by Purpose",
                            xaxis: {
                                title: "Total Rides"
                            },
                            yaxis: {
                                automargin: true
                            },
                            margin: {
                                l: 170,
                                r: 30,
                                t: 60,
                                b: 50
                            },
                            paper_bgcolor: "white",
                            plot_bgcolor: "white"
                        },
                        {
                            responsive: true
                        }
                    );

                });

        }

        loadPurposeChart();
        

        function loadMonthlyChart() {

            const startDate =
                document.querySelector('input[name="startDate"]').value;

            const endDate =
                document.querySelector('input[name="endDate"]').value;

            const params = new URLSearchParams();

            if (startDate && endDate) {
                params.append("startDate", startDate);
                params.append("endDate", endDate);
            }

            fetch("${pageContext.request.contextPath}/monthlyData?" + params)

                .then(response => {
                    if (!response.ok) {
                        throw new Error("Unable to load monthly data");
                    }
                    return response.json();
                })

                .then(data => {

                    const chartData = [{
                        x: data.labels,
                        y: data.values,
                        type: "bar",

                        text: data.values,
                        textposition: "outside",
                        texttemplate: "%{text}",

                        marker: {
                            color: "#16803d"
                        },

                        cliponaxis: false
                    }];

                    const layout = {
                        title: "Monthly Uber Ride Trends",

                        xaxis: {
                            title: "Month"
                        },

                        yaxis: {
                            title: "Number of Rides",
                            rangemode: "tozero"
                        },

                        margin: {
                            t: 60,
                            b: 70,
                            l: 70,
                            r: 40
                        },

                        paper_bgcolor: "white",
                        plot_bgcolor: "white"
                    };

                    Plotly.newPlot(
                        "monthlyChart",
                        chartData,
                        layout,
                        { responsive: true }
                    );
                })

                .catch(error => {
                    document.getElementById("monthlyChart").innerText =
                        "Unable to load monthly chart.";
                    console.error(error);
                });
        }

        loadMonthlyChart();

    </script>

</body>
</html>
