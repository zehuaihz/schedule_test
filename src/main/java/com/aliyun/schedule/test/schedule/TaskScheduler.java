package com.aliyun.schedule.test.schedule;

import com.aliyun.schedule.test.task.Task;
import com.aliyun.schedule.test.task.TaskStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.concurrent.*;

/**
 * @author gmp
 * @desc 任务调度器，负责管理任务队列和执行任务。
 */
@Slf4j
@Component
public class TaskScheduler {
    private  final  Integer corePoolSize=2;
    private final  Integer maxPoolSize=4;
    private final Integer queueSize=10;

    private  PriorityQueue<Task>priorityQueue=new PriorityQueue<>();
    private ThreadPoolExecutor conductPool=new ThreadPoolExecutor(corePoolSize,maxPoolSize,60, TimeUnit.SECONDS, new ArrayBlockingQueue<>(queueSize));;
    //存放当前正在执行的任务
    private ConcurrentHashMap<String,Task> conductMap=new ConcurrentHashMap();
    //正在执行的任务的Future
    private Map<String,Future> doingFutures = new HashMap<>();
    public void addTask(LinkedList<Task> tasks){
        Task temp=tasks.removeFirst();
        temp.setStatus(TaskStatus.WATING.getStatus());
        priorityQueue.offer(temp);
        int currentTime=priorityQueue.peek().getArrived();
        while(tasks.size()>0){
            Task currentTask=priorityQueue.peek();
            Task nextTask=tasks.removeFirst();
            int currentTaskEndTime = currentTime + currentTask.getTime(); // 当前正在运行任务的“理想”结束时间
            if (currentTaskEndTime > nextTask.getArrived()) { // 如果当前正在运行任务的理想结束时间  超过了  下一个任务的开始时间
                currentTask.setTime(currentTask.getTime()-(nextTask.getArrived() - currentTime)); // 先不看优先级，先将当前任务可以运行的时间减去
                currentTime = nextTask.getArrived();
            } else { // 如果当前正在运行任务的理想结束时间  没有超过  下一个任务的开始时间，则当前任务可以执行完
                priorityQueue.poll(); // 当前任务出队
                currentTime = currentTaskEndTime;

                if (nextTask.getArrived() > currentTaskEndTime) { // 如果当前任务结束时，下一次任务还没有达到，那么存在CPU空转(即idle)
                    while (priorityQueue.size() > 0) { // 此时，我们应该从优先队列中取出最优先的任务出来执行，逻辑同上
                        Task idleTask = priorityQueue.peek();
                        int idleTaskEndTime = currentTime + idleTask.getTime();
                        if (idleTaskEndTime > nextTask.getArrived()) {
                            idleTask.setTime(idleTask.getTime()-(nextTask.getArrived() - currentTime));
                            break;
                        } else {
                            priorityQueue.poll();
                            currentTime = idleTaskEndTime;
                        }
                    }
                    currentTime = nextTask.getArrived();
                }
            }

            nextTask.setStatus(TaskStatus.WATING.getStatus());
            priorityQueue.offer(nextTask);
        }
    }

    public void conductTask(){
        if(priorityQueue.isEmpty()){
            System.out.println("No task!");
        }

        while (!priorityQueue.isEmpty()){
            Task pollTask = priorityQueue.poll();
            System.out.println(pollTask.toString());
            pollTask.setStatus(TaskStatus.DOING.getStatus());
            System.out.println(pollTask.toString());
            conductMap.put(pollTask.getTaskId(),pollTask);
            CompletableFuture<String> future=CompletableFuture.supplyAsync(()->{
                try {
                    Thread.sleep(pollTask.getTime());
                    //完成任务
                    finish(pollTask);
                } catch (Exception e) {
                    log.error("Worker call error:{}",e.getMessage());
                }
                return pollTask.getTaskId();
            },conductPool);

            future.thenAccept(System.out::println).join();
        }
    }

    //获取等待队列中待执行任务的状态，若不存在，则返回null
    public String getWaitingTaskStatus(String taskId){
          String status=null;
          while(!priorityQueue.isEmpty()){
              Task task=priorityQueue.peek();
              if(task.getTaskId().equals(taskId)){
                  status=task.getStatus();
                  break;
              }
          }
          return status;
    }

    //获取正在执行的任务的状态，若不存在，则返回null
    public String getDoingTask(String taskId){
        String status=null;
        Task task= conductMap.get(taskId);
        if(null!=task){
            status=task.getStatus();
        }
        return status;
    }

    private void finish(Task task) throws InterruptedException {
        task.setStatus(TaskStatus.FINISIH.getStatus());
        System.out.println(task.toString());
    }

}
