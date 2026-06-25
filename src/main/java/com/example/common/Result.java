package com.example.common;

public class Result<T> {
	 private int code;
	    private String message;
	    private T data;

	    // 无参构造方法（
	    public Result() {
	    }

	    public Result(int code, String message, T data) {
	        this.setCode(code);
	        this.setMessage(message);
	        this.setData(data);
	    }

	    // 静态工厂方法
	    public static <T> Result<T> success(T data) {
	        return new Result<>(200, "success", data);
	    }
	    public static <T> Result<T> success() {
	        return new Result<>(200, "success", null);
	    }
	    public static <T> Result<T> error(String message) {
	        return new Result<>(500, message, null);
	    }

	    public static <T> Result<T> error(int code, String message) {
	        return new Result<>(code, message, null);
	    }

		public int getCode() {return code;}
		public void setCode(int code) {this.code = code;}

		public String getMessage() {return message;}
		public void setMessage(String message) {this.message = message;}

		public T getData() {return data;}
		public void setData(T data) {this.data = data;}
		
		 @Override
		    public String toString() {
		        return "Result{" +
		                "code=" + code +
		                ", message='" + message + '\'' +
		                ", data=" + data +
		                '}';
		    }
}
