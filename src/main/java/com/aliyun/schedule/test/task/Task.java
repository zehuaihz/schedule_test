package com.aliyun.schedule.test.task;

import lombok.Data;
import java.io.Serializable;

/**
 * @author gmp
 * @desc 任务类
 */
@Data
public class Task implements Serializable, Comparable<Task> {
    //Taskid
    private String taskId;
    //优先级
    private Integer priority;
    //预计执行时间
    private Integer time;
    //添加顺序
    private Integer number;
    //到达时间
    private Integer arrived;
    //状态
    private String status= TaskStatus.INIT.getStatus();

    public Task(String taskId,Integer priority,Integer time,Integer number,Integer arrived){
        this.taskId=taskId;
        this.priority=priority;
        this.time=time;
        this.number=number;
        this.arrived=arrived;
    }

    @Override
    public String toString() {
        return new StringBuffer("taskId:").append(taskId).append("|")
                .append("priority:").append(priority).append("|")
                .append("number:").append(number).append("|")
                .append("status:").append(status).toString();
    }

    //比较优先级，优先级相同的时候，比较顺序
    @Override
    public int compareTo(Task o) {
        int result=Integer.compare(this.priority,o.priority);
        if(0==result){
           result=Integer.compare(this.number,o.number);
        }
        return result;
    }
}
