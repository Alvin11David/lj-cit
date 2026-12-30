package librarymanagementsystem.dto;

public record ApiResponse<T>(String status, String message, T data) {

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>("SUCCESS", "OK", data);
    }
}
