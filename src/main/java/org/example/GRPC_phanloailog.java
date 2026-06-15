package org.example;

import GRPC.*;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class GRPC_phanloailog {

    public static void main(String[] args) {

        String host = "36.50.135.242";
        int port = 2240;

        String studentCode = "B22DCVT263";
        String qCode = "qQV4H7tr";

        ManagedChannel channel =
                ManagedChannelBuilder
                        .forAddress(host, port)
                        .usePlaintext()
                        .build();

        try {

            TypedJudgeServiceGrpc.TypedJudgeServiceBlockingStub stub =
                    TypedJudgeServiceGrpc.newBlockingStub(channel);

            TypedJudgeRequest request =
                    TypedJudgeRequest.newBuilder()
                            .setStudentCode(studentCode)
                            .setQuestionAlias(qCode)
                            .build();

            TypedJudgeResponse response =
                    stub.requestTyped(request);

            String requestId = response.getRequestId();

            TextBatchData data =
                    response.getTextBatch();

            Map<String, Integer> counts = new HashMap<>();

            String firstErrorCode = "";

            Pattern pattern = Pattern.compile("code=([A-Za-z0-9_-]+)");

            for (String line : data.getEntriesList()) {

                String[] parts = line.split("\\s+");

                if (parts.length > 0) {
                    String severity = parts[0];

                    counts.put(
                            severity,
                            counts.getOrDefault(severity, 0) + 1
                    );
                }

                if (firstErrorCode.isEmpty()) {

                    Matcher matcher = pattern.matcher(line);

                    if (matcher.find()) {
                        firstErrorCode = matcher.group(1);
                    }
                }
            }

            List<String> values = new ArrayList<>();

            if (!firstErrorCode.isEmpty()) {
                values.add(firstErrorCode);
            }

            TextBatchAnswer answer =
                    TextBatchAnswer.newBuilder()
                            .putAllCounts(counts)
                            .addAllValues(values)
                            .build();

            TypedSubmitRequest submit =
                    TypedSubmitRequest.newBuilder()
                            .setStudentCode(studentCode)
                            .setQuestionAlias(qCode)
                            .setRequestId(requestId)
                            .setTextBatchAnswer(answer)
                            .build();

            TypedSubmitResponse result =
                    stub.submitTyped(submit);

            System.out.println("Status  : " + result.getStatus());
            System.out.println("Message : " + result.getMessage());

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            channel.shutdown();
        }
    }
}

/*
====================================================
ĐỀ BÀI - qQV4H7tt
====================================================

Một dịch vụ gRPC TypedJudgeService được triển khai
trên server tại cổng 2240.

Yêu cầu:

a. Tạo gRPC client plaintext và gọi:
   TypedJudgeService.RequestTyped()

b. Server trả về:
   - request_id
   - text batch ở chế độ severity_counts

   entries chứa danh sách các dòng log.

c. Đếm số dòng theo severity đầu dòng.

Ví dụ:
INFO ...
WARN ...
ERROR ...

=> counts:
INFO -> số dòng INFO
WARN -> số dòng WARN
ERROR -> số dòng ERROR

d. Tìm mã lỗi đầu tiên xuất hiện
theo mẫu:

code=XXXX

Ví dụ:
ERROR code=AUTH001 ...

=> AUTH001

e. SubmitTyped với:

counts = map severity -> số lần xuất hiện

values = danh sách chỉ chứa
mã lỗi đầu tiên tìm được.

====================================================
*/