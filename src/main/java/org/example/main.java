package org.example;
import GRPC.*;
import io.grpc.*;
import java.io.*;

public class main {
    public static void main(String[] args) {
        String serverIp = "36.50.135.242";
        int port = 2240;
        String studentCode = "B22DCVT263";
        String qCode = "gG6odaI6";

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(serverIp, port)
                .usePlaintext()
                .build();

        try {
            JudgeServiceGrpc.JudgeServiceBlockingStub stub = JudgeServiceGrpc.newBlockingStub(channel);

            JudgeRequest request = JudgeRequest.newBuilder()
                    .setStudentCode(studentCode)
                    .setQuestionAlias(qCode)
                    .build();
            JudgeResponse response = stub.request(request);
            String requestId = response.getRequestId();
            String data = response.getData();
            System.out.println("requestId: " + requestId);
            System.out.println("data = " + data);

            long sum = 0;
            for (String s : data.split(",")) sum += Long.parseLong(s.trim());

            String answer = String.valueOf(sum);
            SubmitRequest submitRequest = SubmitRequest.newBuilder()
                    .setStudentCode(studentCode)
                    .setQuestionAlias(qCode)
                    .setRequestId(requestId)
                    .setAnswer(answer)
                    .build();

            SubmitResponse submitResponse = stub.submit(submitRequest);
        } catch (Exception e) {
            e.printStackTrace();
        }finally {
            channel.shutdown();
        }

    }
}
