package com.securefromscratch.busybee.safety;

import java.util.UUID;

public class TaskId {
    private static UUID ZERO = UUID.fromString("00000000-0000-0000-0000-000000000000");
    private UUID m_taskid;

    public TaskId(UUID taskid) {

        if (taskid.equals(ZERO)) {
            throw new IllegalArgumentException("taskid cannot be null or zero");
        }
        m_taskid = taskid;
    }

    public UUID expose() {
        return m_taskid;
    }
}
