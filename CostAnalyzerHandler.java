
package com.aws.costoptimizer;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;

import software.amazon.awssdk.services.costexplorer.CostExplorerClient;
import software.amazon.awssdk.services.costexplorer.model.*;

import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

.
public class CostAnalyzerHandler implements RequestHandler<Object, String> {

    private static final String TABLE_NAME = "aws_cost_data";

    @Override
    public String handleRequest(Object input, Context context) {

        CostExplorerClient costExplorer = CostExplorerClient.create();
        DynamoDbClient dynamoDb = DynamoDbClient.create();

        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        GetCostAndUsageRequest request = GetCostAndUsageRequest.builder()
                .timePeriod(DateInterval.builder()
                        .start(yesterday.toString())
                        .end(today.toString())
                        .build())
                .granularity(Granularity.DAILY)
                .metrics("UnblendedCost")
                .groupBy(GroupDefinition.builder()
                        .type(GroupDefinitionType.DIMENSION)
                        .key("SERVICE")
                        .build())
                .build();

        GetCostAndUsageResponse response = costExplorer.getCostAndUsage(request);

        List<ResultByTime> results = response.resultsByTime();

        for (Group group : results.get(0).groups()) {

            String service = group.keys().get(0);
            double todayCost = Double.parseDouble(
                    group.metrics().get("UnblendedCost").amount()
            );

            double yesterdayCost = getYesterdayCost(dynamoDb, yesterday, service);
            String suggestion = analyzeCost(todayCost, yesterdayCost);

            Map<String, AttributeValue> item = new HashMap<>();
            item.put("date", AttributeValue.builder().s(today.toString()).build());
            item.put("service", AttributeValue.builder().s(service).build());
            item.put("cost", AttributeValue.builder().n(String.valueOf(todayCost)).build());
            item.put("suggestion", AttributeValue.builder().s(suggestion).build());

            dynamoDb.putItem(PutItemRequest.builder()
                    .tableName(TABLE_NAME)
                    .item(item)
                    .build());

            context.getLogger().log(
                service + " | Today: $" + todayCost +
                " | Yesterday: $" + yesterdayCost +
                " | " + suggestion
            );
        }

        return "AWS Cost Optimizer execution completed successfully";
    }

    private double getYesterdayCost(DynamoDbClient dynamoDb,
                                    LocalDate yesterday,
                                    String service) {

        Map<String, AttributeValue> key = new HashMap<>();
        key.put("date", AttributeValue.builder().s(yesterday.toString()).build());
        key.put("service", AttributeValue.builder().s(service).build());

        GetItemResponse response = dynamoDb.getItem(GetItemRequest.builder()
                .tableName(TABLE_NAME)
                .key(key)
                .build());

        if (response.item() == null || !response.item().containsKey("cost")) {
            return 0.0;
        }

        return Double.parseDouble(response.item().get("cost").n());
    }

    private String analyzeCost(double todayCost, double yesterdayCost) {
        if (yesterdayCost > 0 && todayCost > (yesterdayCost * 1.3)) {
            return " Cost spike detected – investigate usage";
        }
        return "Normal usage";
    }
}
