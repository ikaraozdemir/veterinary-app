package com.patika.cohort3.veterinaryapp.utilities;

import com.patika.cohort3.veterinaryapp.result.Result;
import com.patika.cohort3.veterinaryapp.result.ResultData;

public class ResultHelper {

    public static <T> ResultData<T> created(T data) {
        return new ResultData<>(true, Message.CREATED,"201",data);
    }


    public static <T> ResultData<T> success(T data) {
        return new ResultData<>(true, Message.OK,"200",data);
    }

    public static Result ok() {
        return new Result(true, Message.OK,"200");
    }

}