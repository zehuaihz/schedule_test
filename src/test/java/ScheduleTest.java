import com.aliyun.schedule.test.schedule.TaskScheduler;
import com.aliyun.schedule.test.task.Task;
import org.junit.Test;
import javax.annotation.Resource;
import java.util.LinkedList;

public class ScheduleTest {
    @Resource
    TaskScheduler taskScheduler;
    @Test
    public void testScheduleTask(){
        Task taskA=new Task("111222", 3,1000,1,1);
        Task taskB=new Task("222333", 2,1000,2,200);
        Task taskC=new Task("333444", 1,2000,3,300);
        System.out.println(taskA.toString());
        System.out.println(taskB.toString());
        System.out.println(taskC.toString());
        LinkedList<Task> linkedList=new LinkedList<>();
        linkedList.add(taskA);
        linkedList.add(taskB);
        linkedList.add(taskC);
        taskScheduler=new TaskScheduler();
        taskScheduler.addTask(linkedList);
        taskScheduler.conductTask();
    }
}
