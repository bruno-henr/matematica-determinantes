package com.matematica_determinantes.batch;

import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.job.parameters.RunIdIncrementer;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class DeterminanteJobConfig {

	public static final String JOB_NAME = "determinanteJob";

	public static final String STEP_NAME = "calcularDeterminanteStep";

	@Bean
	Job determinanteJob(JobRepository jobRepository, Step calcularDeterminanteStep) {
		return new JobBuilder(JOB_NAME, jobRepository).incrementer(new RunIdIncrementer())
			.start(calcularDeterminanteStep)
			.build();
	}

	@Bean
	Step calcularDeterminanteStep(JobRepository jobRepository, PlatformTransactionManager transactionManager,
			CalcularDeterminanteTasklet calcularDeterminanteTasklet) {
		return new StepBuilder(STEP_NAME, jobRepository)
			.tasklet(calcularDeterminanteTasklet, transactionManager)
			.build();
	}

}