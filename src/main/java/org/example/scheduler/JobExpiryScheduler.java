
package org.example.scheduler;

import org.example.service.JobService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class JobExpiryScheduler {

    private final JobService jobService;

    public JobExpiryScheduler(JobService jobService) {
        this.jobService = jobService;
    }

    @Scheduled(cron = "0 0 0 * * *", zone = "Asia/Kolkata")
    public void expireJobsAutomatically() {
        jobService.expireJobs();
    }
}
