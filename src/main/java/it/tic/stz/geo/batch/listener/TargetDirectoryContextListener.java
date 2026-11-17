/**
 * ═════════════════════════════════════════════════════════════
 * 📄 FILE     : null.java
 * 📁 PACKAGE  : stz-geo-it.tic.stz.geo.batch.listener
 * 👤 AUTHOR   : stz
 * 🕒 CREATED  : 26. 10. 6.
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 📝 DESCRIPTION
 * -
 * ═════════════════════════════════════════════════════════════
 * ═════════════════════════════════════════════════════════════
 * 🔄 CHANGE LOG
 * - DATE : 2026/10/06 | Author : stz | 최초 생성
 * ═════════════════════════════════════════════════════════════
 */
package it.tic.stz.geo.batch.listener;


import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.annotation.BeforeJob;
import org.springframework.batch.core.job.JobExecution;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

@Component
public class TargetDirectoryContextListener {
    
    @BeforeJob
    public void addJobContext(JobExecution jobExecution) {
        JobParameters jp = jobExecution.getJobParameters();
        
        String baseDirectory = jp.getString("baseDirectory");
        String requestDate = jp.getString("requestDate");
        
        String targetDirectory = Path.of(baseDirectory)
            .resolve(requestDate)
            .toString();

        jobExecution.getExecutionContext()
                .putString("targetDirectory", targetDirectory);
        
    }
    
}
