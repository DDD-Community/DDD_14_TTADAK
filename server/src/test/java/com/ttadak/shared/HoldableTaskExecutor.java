package com.ttadak.shared;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.core.task.TaskExecutor;
import org.springframework.core.task.TaskRejectedException;

/**
 * {@code @Async} 메서드를 부른 스레드에서 실행한다. {@link #hold()} 뒤에는 작업을 받기만 하고 실행하지 않아, 부른 쪽이 작업을 기다리지 않는지 sleep 없이 확인한다.
 * {@link #reject()} 뒤에는 실행기가 가득 찬 것처럼 작업을 거절한다.
 * 컨텍스트를 여러 테스트가 함께 쓰므로, 멈춘 테스트는 {@link #release()}를 반드시 부른다.
 */
public class HoldableTaskExecutor implements TaskExecutor {

    private final List<Runnable> heldTasks = new CopyOnWriteArrayList<>();
    private volatile boolean holding;
    private volatile boolean rejecting;

    @Override
    public void execute(Runnable task) {
        if (rejecting) {
            throw new TaskRejectedException("테스트가 실행기를 가득 찬 것으로 두었다");
        }
        if (holding) {
            heldTasks.add(task);
            return;
        }
        task.run();
    }

    public void hold() {
        holding = true;
    }

    /** 실행기가 가득 찬 것처럼 작업을 거절한다. */
    public void reject() {
        rejecting = true;
    }

    /** 멈춤과 거절을 풀고, 받아 둔 작업은 실행하지 않고 버린다. */
    public void release() {
        holding = false;
        rejecting = false;
        heldTasks.clear();
    }

    public int heldTaskCount() {
        return heldTasks.size();
    }

}
