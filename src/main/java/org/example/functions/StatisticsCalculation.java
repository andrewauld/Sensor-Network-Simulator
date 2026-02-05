package org.example.functions;

import java.util.*;
import java.sql.*;
import com.microsoft.azure.functions.annotation.*;
import com.microsoft.azure.functions.*;

import static org.example.functions.DataSimulation.getConnection;


public class StatisticsCalculation
{
    @FunctionName("CalculateStatistics")
    public HttpResponseMessage run(
            @HttpTrigger(name = "req", methods = {HttpMethod.GET}, authLevel = AuthorizationLevel.FUNCTION) HttpRequestMessage<Optional<String>> request,
            final ExecutionContext context) throws SQLException
    {
        context.getLogger().info("Received request to calculate statistics");

        Connection database = getConnection();

        PreparedStatement statement = database.prepareStatement(
                "SELECT sensor_id, " +
                        "MIN(temperature) AS tempMin, " +
                        "MAX(temperature) AS tempMax, " +
                        "AVG(temperature) AS tempAvg, " +
                        "MIN(windspeed) AS windSpeedMin, " +
                        "MAX(windspeed) AS windSpeedMax, " +
                        "AVG(windspeed) AS windSpeedAvg, " +
                        "MIN(relative_humidity) AS relHumidityMin, " +
                        "MAX(relative_humidity) AS relHumidityMax, " +
                        "AVG(relative_humidity) AS relHumidityAvg, " +
                        "MIN(co2) AS co2Min, " +
                        "MAX(co2) AS co2Max, " +
                        "AVG(co2) AS co2Avg " +
                        "FROM sensors GROUP BY sensor_id " +
                        "ORDER BY sensor_id ASC");

        ResultSet resultSet = statement.executeQuery();

        List<Map<String, Object>> result = new ArrayList<>();

        while (resultSet.next())
        {
            Map<String, Object> row = new HashMap<>();
            row.put("sensor_id", resultSet.getInt("sensor_id"));
            row.put("tempMin", resultSet.getDouble("tempMin"));
            row.put("tempMax", resultSet.getDouble("tempMax"));
            row.put("tempAvg", resultSet.getDouble("tempAvg"));
            row.put("windSpeedMin", resultSet.getDouble("windSpeedMin"));
            row.put("windSpeedMax", resultSet.getDouble("windSpeedMax"));
            row.put("windSpeedAvg", resultSet.getDouble("windSpeedAvg"));
            row.put("relativeHumidityMin", resultSet.getDouble("relHumidityMin"));
            row.put("relativeHumidityMax", resultSet.getDouble("relHumidityMax"));
            row.put("relativeHumidityAvg", resultSet.getDouble("relHumidityAvg"));
            row.put("co2Min", resultSet.getDouble("co2Min"));
            row.put("co2Max", resultSet.getDouble("co2Max"));
            row.put("co2Avg", resultSet.getDouble("co2Avg"));
            result.add(row);
        }

        resultSet.close();
        statement.close();
        database.close();

        return request.createResponseBuilder(HttpStatus.OK).body(result).build();
    }
}
