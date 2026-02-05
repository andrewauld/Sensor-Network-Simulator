package org.example.functions;

import com.microsoft.azure.functions.*;
import com.microsoft.azure.functions.annotation.AuthorizationLevel;
import com.microsoft.azure.functions.annotation.FunctionName;
import com.microsoft.azure.functions.annotation.HttpTrigger;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class DataSimulationTest
{
    @FunctionName("DataSimulationTest")
    public HttpResponseMessage testRun(
            @HttpTrigger(name = "req", methods = {HttpMethod.GET}, authLevel = AuthorizationLevel.FUNCTION)
            HttpRequestMessage<Optional<String>> request,
            final ExecutionContext context) throws SQLException, IOException, InterruptedException
    {

        new DataSimulation().run("manualTest", context);
        return request.createResponseBuilder(HttpStatus.OK).body("Simulate Data executed manually").build();

    }

}
