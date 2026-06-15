package org.example;

import GRPC.TransactionRecord;
import GRPC.TransactionRiskAnswer;
import GRPC.TransactionRiskBatchData;
import GRPC.TypedJudgeRequest;
import GRPC.TypedJudgeResponse;
import GRPC.TypedJudgeServiceGrpc;
import GRPC.TypedSubmitRequest;
import GRPC.TypedSubmitResponse;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

import java.util.ArrayList;
import java.util.List;

public class GRCP_danhgiaruiro {
    public static void main(String[] args) {
        String serverIp = "36.50.135.242";
        int port = 2240;

        String studentCode = "B22DCVT263";
        String qCode = "DDnEqET1"; // đổi đúng mã câu hỏi gRPC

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

            TransactionRiskBatchData batchData =
                    response.getTransactionRiskBatch();

            List<String> highRiskIds = new ArrayList<>();
            double totalHighRiskAmount = 0.0;

            for (TransactionRecord transaction : batchData.getTransactionsList()) {
                boolean isHighRisk =
                        transaction.getAmount() >= 5000
                                || transaction.getChargebackCount() >= 2
                                || (transaction.getNewDevice()
                                && !transaction.getCountry().equals("VN"));

                if (isHighRisk) {
                    highRiskIds.add(transaction.getTransactionId());
                    totalHighRiskAmount += transaction.getAmount();
                }
            }

            totalHighRiskAmount =
                    Math.round(totalHighRiskAmount * 100.0) / 100.0;

            TransactionRiskAnswer answer =
                    TransactionRiskAnswer.newBuilder()
                            .addAllHighRiskTransactionIds(highRiskIds)
                            .setReviewCount(highRiskIds.size())
                            .setTotalHighRiskAmount(totalHighRiskAmount)
                            .build();

            TypedSubmitRequest submitRequest =
                    TypedSubmitRequest.newBuilder()
                            .setStudentCode(studentCode)
                            .setQuestionAlias(qCode)
                            .setRequestId(requestId)
                            .setTransactionRiskAnswer(answer)
                            .build();

            TypedSubmitResponse submitResponse =
                    stub.submitTyped(submitRequest);

            System.out.println("requestId = " + requestId);
            System.out.println("highRiskIds = " + highRiskIds);
            System.out.println("reviewCount = " + highRiskIds.size());
            System.out.println("totalHighRiskAmount = " + totalHighRiskAmount);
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

b. Nhận request_id và transaction_risk_batch.

c. Giao dịch high risk nếu:
amount >= 5000
hoặc chargeback_count >= 2
hoặc new_device = true và country khác VN.

d. SubmitTyped với:
high_risk_transaction_ids,
review_count,
total_high_risk_amount.
*/