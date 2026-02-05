package org.example.functions;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.sql.*;

import com.microsoft.azure.functions.annotation.*;
import com.microsoft.azure.functions.*;

/**
 * Azure Functions with HTTP Trigger.
 */
public class DataSimulation
{

    private static final int tempMin = 5;
    private static final int tempMax = 18;
    private static final int windMin = 12;
    private static final int windMax = 24;
    private static final int relHumidityMin = 30;
    private static final int relHumidityMax = 60;
    private static final int co2Min = 400;
    private static final int co2Max = 1600;

    public static Connection getConnection() throws SQLException
    {
        String conn = System.getenv("SqlConnectionString");
        return DriverManager.getConnection(conn);
    }

    @FunctionName("SimulateData")
    public void run(
            @TimerTrigger(name = "timer", schedule = "0 */10 * * * *") String timer,
            final ExecutionContext context) throws SQLException, IOException, InterruptedException
    {
        context.getLogger().info("Java TimerTrigger: " + timer);

        Connection database = getConnection();

        PreparedStatement statement =
                database.prepareStatement("INSERT INTO sensors(sensor_id, time_recorded, temperature, windspeed, relative_humidity, co2) " +
                        "VALUES(?, ?, ?, ?, ?, ?)");

        for (int i = 0; i < 20; i++)
        {
            int sensorId = i + 1;
            LocalDateTime timeRecorded = LocalDateTime.now();
            int temperature = (int) (Math.random() * (tempMax - tempMin) + tempMin);
            int windspeed = (int) (Math.random() * (windMax - windMin) + windMin);
            int relHumidity = (int) (Math.random() * (relHumidityMax - relHumidityMin) + relHumidityMin);
            int co2 = (int) (Math.random() * (co2Max - co2Min) + co2Min);

            statement.setInt(1, sensorId);
            statement.setTimestamp(2, Timestamp.valueOf(timeRecorded));
            statement.setInt(3, temperature);
            statement.setInt(4, windspeed);
            statement.setInt(5, relHumidity);
            statement.setInt(6, co2);
            statement.executeUpdate();
        }

        statement.close();
        database.close();

        String calculateStatisticsURL = System.getenv("FunctionConnectionString");

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest httpRequest = HttpRequest.newBuilder().uri(URI.create(calculateStatisticsURL)).GET().build();

        HttpResponse<String> response = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());

        context.getLogger().info("CalculateStatistics function triggered through HTTP: " + response.body());

    }
}
