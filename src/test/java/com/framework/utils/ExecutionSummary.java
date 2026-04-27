package com.framework.utils;

import java.util.concurrent.atomic.AtomicInteger;

public class ExecutionSummary {

    public static AtomicInteger total = new AtomicInteger(0);
    public static AtomicInteger passed = new AtomicInteger(0);
    public static AtomicInteger failed = new AtomicInteger(0);
    public static AtomicInteger slaBreached = new AtomicInteger(0);

}