package org.example;
import GRPC.*;
import io.grpc.ManagedChannelBuilder;
import  io.grpc.ManagedChannel;

public class Khung_TypedJu {
    public static void main(String[] args) {
        String serverIp = "36.50.135.242";
        int Port = 2240;
        String studentCode = "B22DCVT263";
        String qCode = "FPToIc6D";

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(serverIp, Port)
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
            System.out.println("requestId = " + response.getRequestId());
            System.out.println("response = " + response);
        } catch (Exception e) {
            e.printStackTrace();
        }finally {
            channel.shutdown();
        }
    }
}
