package com.aliyun.schedule.test.task;

/**
 * @author gmp
 * @desc 任务状态 正在执行的任务和等待队列中的任务
 */
public enum TaskStatus {
    INIT("INIT"),
    //执行状态
    DOING("DOING"),
   //等待状态
    WATING("WATING"),
    //完成
    FINISIH("FINISIH"),
    //停止
    STOP("STOP"),
    //异常
    ERROR("ERROR");
    private final String status;
    TaskStatus(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
