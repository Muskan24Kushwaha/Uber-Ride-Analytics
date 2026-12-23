# Uber Ride Analytics and Visualization System

## About the Project
The Uber Ride Analytics and Visualization System is a Java-based web application designed to analyze Uber ride data and present meaningful insights through interactive dashboards and charts.

The project helps users explore ride patterns, understand travel behavior, and analyze different aspects of Uber trips.

## Technologies Used
- Java
- JSP (JavaServer Pages)
- Servlets
- JDBC
- MySQL
- HTML
- JavaScript
- Apache Tomcat

## Key Features
- Interactive analytics dashboard
- Ride statistics and summary insights
- Monthly ride analysis
- Purpose-based ride analysis
- Category-wise visualization
- Day and night ride analysis
- Weekday analysis
- Ride distance analysis
- Ride heatmap visualization
- Database connectivity using JDBC

## Dataset
The project uses the Uber ride dataset (`UberDataset.csv`) containing ride-related information for analysis.

## Project Structure
```text
UberRideAnalytics/
│
├── UberDataset.csv
├── .gitignore
└── src/
    └── main/
        ├── java/
        │   └── com/uber/
        │       ├── servlet/
        │       └── util/
        │
        └── webapp/
            ├── dashboard.jsp
            ├── charts/
            ├── WEB-INF/
            └── META-INF/
```

## Requirements
- Java JDK 17 or compatible version
- Apache Tomcat 10.1
- MySQL 8.0
- Eclipse IDE for Enterprise Java and Web Developers
- MySQL Connector/J

## Database Configuration
The application connects to MySQL using JDBC.

Configure these environment variables in the Tomcat server:

- `DB_USER` – Your MySQL username
- `DB_PASSWORD` – Your MySQL password

Create the required database and table in MySQL and import the dataset before running the application.

## How to Run
1. Clone this repository.
2. Import the project into Eclipse as an existing project.
3. Configure the MySQL database and required environment variables.
4. Configure Apache Tomcat.
5. Run the project on the server.
6. Open the dashboard:

```text
http://localhost:8080/UberRideAnalytics/dashboard.jsp
```
## Project Screenshots

### Main Dashboard
![Uber Dashboard](screenshots/dashboard.jpeg)

### Monthly Ride Analysis
![Monthly Analysis](screenshots/monthly-analysis.jpeg)

### Purpose Analysis
![Purpose Analysis](screenshots/purpose-analysis.jpeg)

### Category Analysis
![Category Analysis](screenshots/category-analysis.jpeg)

### Ride Activity Heatmap
![Ride Activity Heatmap](screenshots/ride-activity-heatmap.jpeg)


## Author
**Muskan Kushwaha**

B.Tech – Computer Science and Engineering
