package org.example;
import GRPC.*;
import io.grpc.*;

public class GRPC_baogiavchuyen {
    public static void main(String[] args) {
        String serverIp= "36.50.135.242";
        int port = 2240;
        String studentCode = "B22DCVT263";
        String qCode = "FPToIc6D";

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(serverIp,port)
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
            ShippingQuoteData data = response.getShippingQuote();
            double weightKg = data.getWeightKg();
            int maxEtaDays= data.getMaxEtaDays();
            CarrierQuote bestQuote = null;
            double bestFee = Double.MAX_VALUE;

            for (CarrierQuote quote : data.getQuotesList()) {

                if (quote.getEtaDays() > maxEtaDays) {
                    continue;
                }

                double totalFee =
                        quote.getBaseFee()
                                + weightKg * quote.getPerKgFee();

                totalFee =
                        Math.round(totalFee * 100.0) / 100.0;

                if (bestQuote == null
                        || totalFee < bestFee
                        || (Math.abs(totalFee - bestFee) < 0.000001
                        && quote.getReliability() >
                        bestQuote.getReliability())) {

                    bestQuote = quote;
                    bestFee = totalFee;
                }
            }

            ShippingQuoteAnswer answer =
                    ShippingQuoteAnswer.newBuilder()
                            .setCarrier(bestQuote.getCarrier())
                            .setTotalFee(bestFee)
                            .setEtaDays(bestQuote.getEtaDays())
                            .build();

            TypedSubmitRequest submitRequest =
                    TypedSubmitRequest.newBuilder()
                            .setStudentCode(studentCode)
                            .setQuestionAlias(qCode)
                            .setRequestId(requestId)
                            .setShippingQuoteAnswer(answer)
                            .build();

            TypedSubmitResponse submitResponse =
                    stub.submitTyped(submitRequest);

            System.out.println(submitResponse.getStatus());
            System.out.println(submitResponse.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        }finally {
            channel.shutdown();
        }
    }
}
