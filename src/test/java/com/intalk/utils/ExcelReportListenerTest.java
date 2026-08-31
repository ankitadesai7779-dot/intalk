package com.intalk.utils;

import org.testng.Assert;
import org.testng.annotations.Test;

public class ExcelReportListenerTest {

    @Test
    public void resolvesApiClassesToRestExecutionResults() {
        Assert.assertEquals(ExcelReportListener.resolveModuleName("SetMultipleAgentQueueApiTest"), "REST Execution Results");
        Assert.assertEquals(ExcelReportListener.resolveModuleName("UserApiTest"), "REST Execution Results");
    }
}
