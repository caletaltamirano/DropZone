package common.util;

import java.io.Serializable;

/**
 * Generic wrapper for all server responses.
 *
 * @param <T> the type of the payload data
 */
public class Response<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private boolean success;
    private String message;
    private T data;

    private Response(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    /**
     * Creates a successful response with data.
     */
    public static <T> Response<T> ok(T data) {
        return new Response<>(true, "OK", data);
    }

    /**
     * Creates a successful response with a custom message and data.
     */
    public static <T> Response<T> ok(String message, T data) {
        return new Response<>(true, message, data);
    }

    /**
     * Creates a failed response with an error message.
     */
    public static <T> Response<T> error(String message) {
        return new Response<>(false, message, null);
    }

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }

    @Override
    public String toString() {
        return "Response{success=" + success
                + ", message='" + message + "', data=" + data + "}";
    }
}
