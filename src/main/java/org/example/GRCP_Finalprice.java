package org.example;

import GRPC.*;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GRCP_Finalprice {
    public static void main(String[] args) {
        String serverIp = "36.50.135.242";
        int port = 2240;

        String studentCode = "B22DCVT263";
        String qCode = "SXDCQebb";

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(serverIp, port)
                .usePlaintext()
                .build();

        try {
            JudgeServiceGrpc.JudgeServiceBlockingStub stub =
                    JudgeServiceGrpc.newBlockingStub(channel);

            JudgeRequest request = JudgeRequest.newBuilder()
                    .setStudentCode(studentCode)
                    .setQuestionAlias(qCode)
                    .build();

            JudgeResponse response = stub.request(request);

            String requestId = response.getRequestId();
            String data = response.getData();

            System.out.println("data = " + data);


            double price = extractDouble(data, "price");
            double taxRate = extractDouble(data, "taxRate");
            double discount = extractDouble(data, "discount");

            double finalPrice = price * (1 + taxRate / 100) - discount;

            String answer = String.format(Locale.US, "%.2f", finalPrice);

            System.out.println("answer is " + answer);

            SubmitRequest submitRequest = SubmitRequest.newBuilder()
                    .setStudentCode(studentCode)
                    .setQuestionAlias(qCode)
                    .setRequestId(requestId)
                    .setAnswer(answer)
                    .build();

            SubmitResponse submitResponse = stub.submit(submitRequest);


        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            channel.shutdown();
        }
    }

    private static double extractDouble(String json, String key) {
        String pattern = "\"" + key + "\"\\s*:\\s*([0-9.]+)";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(pattern);
        java.util.regex.Matcher m = p.matcher(json);

        if (m.find()) {
            return Double.parseDouble(m.group(1));
        }
        throw new RuntimeException();
    }
}
/*
DE BAI CHUNG:

Tao gRPC client plaintext toi server cong 2240.

Goi JudgeService.Request voi:
student_code va question_alias.

Neu thanh cong, server tra ve:
request_id va data.

Phan xu ly data va Submit se thay doi tuy tung bai.
*/