package org.example;
import GRPC.*;
import io.grpc.ManagedChannelBuilder;
import io.grpc.ManagedChannel;

public class Khung_Judge {
    public static void main(String[] args) {
        String serverIp = "36.50.135.242";
        int Port = 2240;
        String studentCode = "B22DCVT263";
        String qCode =  "FPToIc6D";

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(serverIp,Port)
                .usePlaintext()
                .build();
        try{
            JudgeServiceGrpc.JudgeServiceBlockingStub stub =
                    JudgeServiceGrpc.newBlockingStub(channel);
            JudgeRequest request = JudgeRequest.newBuilder()
                    .setStudentCode(studentCode)
                    .setQuestionAlias(qCode)
                    .build();
            JudgeResponse response = stub.request(request);

        } catch (Exception e) {
            e.printStackTrace();
        }finally {
            channel.shutdown();
        }
    }
}
