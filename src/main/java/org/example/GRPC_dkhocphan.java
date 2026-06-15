package org.example;
import GRPC.*;
import io.grpc.*;

import java.util.*;

public class GRPC_dkhocphan {
    public static void main(String[] args) {
        String serverIp = "36.50.135.242";
        int port = 2240;
        String studentCode = "B22DCVT263";
        String qCode = "wp92hQGY";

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

            EnrollmentData data = response.getEnrollment();

            Set<String> completed = new HashSet<>(data.getCompletedCoursesList());

            List<String> missingCourses = new ArrayList<>();

            for (String course : data.getRequiredCoursesList()) {
                if (!completed.contains(course)) {
                    missingCourses.add(course);
                }
            }

            Collections.sort(missingCourses);

            double gpaGap = Math.max(0, data.getMinGpa() - data.getGpa());
            gpaGap = Math.round(gpaGap * 100.0) / 100.0;

            boolean eligible = missingCourses.isEmpty() && gpaGap == 0;

            EnrollmentAnswer answer = EnrollmentAnswer.newBuilder()
                    .setEligible(eligible)
                    .addAllMissingCourses(missingCourses)
                    .setGpaGap(gpaGap)
                    .build();

            TypedSubmitRequest submitRequest = TypedSubmitRequest.newBuilder()
                    .setStudentCode(studentCode)
                    .setQuestionAlias(qCode)
                    .setRequestId(requestId)
                    .setEnrollmentAnswer(answer)
                    .build();

            TypedSubmitResponse submitResponse = stub.submitTyped(submitRequest);

            System.out.println("eligible = " + eligible);
            System.out.println("missingCourses = " + missingCourses);
            System.out.println("gpaGap = " + gpaGap);
            System.out.println("status = " + submitResponse.getStatus());
            System.out.println("message = " + submitResponse.getMessage());

        } catch (Exception e) {
            e.printStackTrace();
        }finally {
            channel.shutdown();
        }
    }
}

