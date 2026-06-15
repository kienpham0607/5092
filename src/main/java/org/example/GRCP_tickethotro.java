package org.example;

import GRPC.*;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.*;

public class GRCP_tickethotro {

    public static void main(String[] args) {

        String host = "36.50.135.242";
        int port = 2240;

        String studentCode = "B22DCVT263";
        String qCode = "76549RAU";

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

            int account = 0;
            int payment = 0;
            int refund = 0;
            int shipping = 0;

            for (String entry : data.getEntriesList()) {
                String s = entry.toLowerCase();

                if (s.contains("account")) {
                    account++;
                }

                if (s.contains("payment")) {
                    payment++;
                }

                if (s.contains("refund")) {
                    refund++;
                }

                if (s.contains("shipping")) {
                    shipping++;
                }
            }

            Map<String, Integer> counts = new HashMap<>();
            List<String> values = new ArrayList<>();

            if (account > 0) {
                counts.put("account", account);
                values.add("account");
            }

            if (payment > 0) {
                counts.put("payment", payment);
                values.add("payment");
            }

            if (refund > 0) {
                counts.put("refund", refund);
                values.add("refund");
            }

            if (shipping > 0) {
                counts.put("shipping", shipping);
                values.add("shipping");
            }

            Collections.sort(values);

            TextBatchAnswer answer =
                    TextBatchAnswer.newBuilder()
                            .addAllValues(values)
                            .putAllCounts(counts)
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

            System.out.println("values = " + values);
            System.out.println("counts = " + counts);
            System.out.println("status = " + result.getStatus());
            System.out.println("message = " + result.getMessage());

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

b. Nhận request_id và text_batch ở chế độ ticket_tags,
gồm danh sách entries.

c. Đếm số entry chứa từng nhãn:
account, payment, refund, shipping.

So khớp không phân biệt hoa thường.

d. SubmitTyped với:
counts là map nhãn sang số lần xuất hiện,
values là danh sách các nhãn có xuất hiện.

e. values sắp xếp tăng dần theo tên nhãn.
Không thêm nhãn có số lần xuất hiện bằng 0.
*/