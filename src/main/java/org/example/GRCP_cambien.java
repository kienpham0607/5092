package org.example;

import GRPC.*;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GRCP_cambien {
    public static void main(String[] args) {
        String serverIp = "36.50.135.242";
        int port = 2240;

        String studentCode = "B22DCVT263";
        String qCode = "hJlpKAec"; // đổi thành mã câu hỏi của bạn

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(serverIp, port)
                .usePlaintext()
                .build();

        try {
            TypedJudgeServiceGrpc.TypedJudgeServiceBlockingStub stub =
                    TypedJudgeServiceGrpc.newBlockingStub(channel);

            TypedJudgeRequest request = TypedJudgeRequest.newBuilder()
                    .setStudentCode(studentCode)
                    .setQuestionAlias(qCode)
                    .build();

            TypedJudgeResponse response = stub.requestTyped(request);

            String requestId = response.getRequestId();

            SensorTelemetryData data = response.getSensorTelemetry();

            double threshold = data.getThreshold();

            List<Double> values = new ArrayList<>();

            double sum = 0;
            int anomalyCount = 0;

            for (SensorReading reading : data.getReadingsList()) {
                double value = reading.getValue();

                values.add(value);
                sum += value;

                if (value > threshold) {
                    anomalyCount++;
                }
            }

            double average = sum / values.size();

            Collections.sort(values);

            int p95Index = (int) Math.ceil(values.size() * 0.95) - 1;
            double p95 = values.get(p95Index);

            average = Math.round(average * 100.0) / 100.0;
            p95 = Math.round(p95 * 100.0) / 100.0;

            SensorTelemetryAnswer answer =
                    SensorTelemetryAnswer.newBuilder()
                            .setAverage(average)
                            .setP95(p95)
                            .setAnomalyCount(anomalyCount)
                            .build();

            TypedSubmitRequest submitRequest =
                    TypedSubmitRequest.newBuilder()
                            .setStudentCode(studentCode)
                            .setQuestionAlias(qCode)
                            .setRequestId(requestId)
                            .setSensorTelemetryAnswer(answer)
                            .build();

            TypedSubmitResponse submitResponse =
                    stub.submitTyped(submitRequest);

            System.out.println("average = " + average);
            System.out.println("p95 = " + p95);
            System.out.println("anomalyCount = " + anomalyCount);
            System.out.println("status = " + submitResponse.getStatus());
            System.out.println("message = " + submitResponse.getMessage());

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            channel.shutdown();
        }
    }
}

/*
Đề bài:

gRPC TypedJudgeService cổng 2240.

a. Gọi RequestTyped với:
student_code, question_alias.

b. Nhận request_id và sensor_telemetry.

c. Tính:
average = trung bình tất cả value.
p95 = phần tử tại vị trí ceil(n * 0.95) - 1 sau khi sắp xếp tăng dần.
anomaly_count = số reading có value > threshold.

d. SubmitTyped với:
average, p95, anomaly_count.
*/