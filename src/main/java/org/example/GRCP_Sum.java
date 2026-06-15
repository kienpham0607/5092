import GRPC.*;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

public class GRCP_Sum {
    public static void main(String[] args) {
        String serverIp = "36.50.135.242";
        int port = 2240;

        String studentCode = "B22DCVT263";
        String questionAlias = "gG6odaI6"; // đổi thành mã câu hỏi của bạn

        ManagedChannel channel = ManagedChannelBuilder
                .forAddress(serverIp, port)
                .usePlaintext()
                .build();

        try {
            JudgeServiceGrpc.JudgeServiceBlockingStub stub =
                    JudgeServiceGrpc.newBlockingStub(channel);

            JudgeRequest request = JudgeRequest.newBuilder()
                    .setStudentCode(studentCode)
                    .setQuestionAlias(questionAlias)
                    .build();

            JudgeResponse response = stub.request(request);

            String requestId = response.getRequestId();
            String data = response.getData();

            System.out.println("requestId = " + requestId);
            System.out.println("data = " + data);

            long sum = 0;
            String[] arr = data.split(",");

            for (String s : arr) {
                sum += Long.parseLong(s.trim());
            }

            String answer = String.valueOf(sum);

            SubmitRequest submitRequest = SubmitRequest.newBuilder()
                    .setStudentCode(studentCode)
                    .setQuestionAlias(questionAlias)
                    .setRequestId(requestId)
                    .setAnswer(answer)
                    .build();

            SubmitResponse submitResponse = stub.submit(submitRequest);

            System.out.println("answer = " + answer);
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

Kết nối gRPC tới server cổng 2240, plaintext.

a. Gọi JudgeService.Request với:
student_code, question_alias.

b. Nhận:
request_id, data.

c. Tách data thành các số nguyên và tính tổng.

d. Gọi JudgeService.Submit với:
student_code, question_alias, request_id, answer.

e. answer là tổng dạng chuỗi.
*/