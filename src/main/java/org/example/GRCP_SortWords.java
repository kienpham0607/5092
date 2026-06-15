package org.example;

import GRPC.*;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.Arrays;

public class GRCP_SortWords {

    public static void main(String[] args) {

        String studentCode = "B22DCVT263";
        String qCode = "kkGxf3t3";

        ManagedChannel channel =
                ManagedChannelBuilder
                        .forAddress("36.50.135.242", 2240)
                        .usePlaintext()
                        .build();

        try {

            JudgeServiceGrpc.JudgeServiceBlockingStub stub =
                    JudgeServiceGrpc.newBlockingStub(channel);

            JudgeRequest request =
                    JudgeRequest.newBuilder()
                            .setStudentCode(studentCode)
                            .setQuestionAlias(qCode)
                            .build();

            JudgeResponse response =
                    stub.request(request);

            String requestId = response.getRequestId();
            String data = response.getData();

            String[] words = data.split(",");

            Arrays.sort(words, String.CASE_INSENSITIVE_ORDER);

            String answer = String.join(",", words);

            SubmitRequest submitRequest =
                    SubmitRequest.newBuilder()
                            .setStudentCode(studentCode)
                            .setQuestionAlias(qCode)
                            .setRequestId(requestId)
                            .setAnswer(answer)
                            .build();

            SubmitResponse submitResponse =
                    stub.submit(submitRequest);

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            channel.shutdown();
        }
    }
}
/*
Đề bài:

gRPC JudgeService cổng 2240.

a. Gọi Request với:
student_code, question_alias.

b. Nhận request_id và data là chuỗi từ phân tách bằng dấu phẩy.

c. Sắp xếp danh sách từ theo thứ tự từ điển,
không phân biệt hoa thường.

d. Submit answer là chuỗi đã sắp xếp,
nối bằng dấu phẩy.
*/