package com.minicloud.service;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.model.HostConfig;
import com.github.dockerjava.api.model.PortBinding;
import com.github.dockerjava.api.model.Statistics;
import com.github.dockerjava.core.DefaultDockerClientConfig;
import com.github.dockerjava.core.DockerClientBuilder;
import com.github.dockerjava.core.DockerClientConfig;
import com.github.dockerjava.httpclient5.ApacheDockerHttpClient;
import com.github.dockerjava.transport.DockerHttpClient;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.io.IOException;

@Service
public class DockerService {

    private final DockerClient dockerClient;

    public DockerService() {
        try {
            String os = System.getProperty("os.name").toLowerCase();
            String dockerHost = os.contains("win") ? "tcp://localhost:2375" : "unix:///var/run/docker.sock";

            DockerClientConfig config = DefaultDockerClientConfig.createDefaultConfigBuilder()
                    .withDockerHost(dockerHost)
                    .build();

            DockerHttpClient httpClient = new ApacheDockerHttpClient.Builder()
                    .dockerHost(config.getDockerHost())
                    .sslConfig(config.getSSLConfig())
                    .maxConnections(100)
                    .connectionTimeout(Duration.ofSeconds(30))
                    .responseTimeout(Duration.ofSeconds(45))
                    .build();

            this.dockerClient = DockerClientBuilder.getInstance(config)
                    .withDockerHttpClient(httpClient)
                    .build();
            
            // Validate connection
            dockerClient.pingCmd().exec();
        } catch (Exception e) {
            throw new RuntimeException("Failed to connect to Docker daemon. Ensure Docker Desktop is running.", e);
        }
    }

    /**
     * Week 1: Launch a Tomcat container (EC2-like)
     * Overloaded method to match the signature in the task description.
     */
    public String launchTomcatContainer() {
        return launchTomcatContainer("tomcat-" + System.currentTimeMillis());
    }

    public String launchTomcatContainer(String instanceName) {
        try {
            dockerClient.pullImageCmd("tomcat:latest").start().awaitCompletion();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while pulling Tomcat image", e);
        }

        CreateContainerResponse container = dockerClient.createContainerCmd("tomcat:latest")
                .withName(instanceName)
                .withHostConfig(HostConfig.newHostConfig().withPortBindings(PortBinding.parse("8080:8080")))
                .exec();

        dockerClient.startContainerCmd(container.getId()).exec();
        return container.getId();
    }

    /**
     * Week 2: Launch a MySQL container (RDS-like)
     * Maps host port dynamically starting from 33061.
     */
    public String launchMysqlInstance(String instanceName, String dbName, String rootPassword, int hostPort) {
        try {
            dockerClient.pullImageCmd("mysql:8.0").start().awaitCompletion();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while pulling MySQL image", e);
        }

        CreateContainerResponse container = dockerClient.createContainerCmd("mysql:8.0")
                .withName(instanceName)
                .withEnv("MYSQL_ROOT_PASSWORD=" + rootPassword, "MYSQL_DATABASE=" + dbName)
                .withHostConfig(HostConfig.newHostConfig().withPortBindings(PortBinding.parse(hostPort + ":3306")))
                .exec();

        dockerClient.startContainerCmd(container.getId()).exec();
        return container.getId();
    }

    public void stopContainer(String containerId) {
        dockerClient.stopContainerCmd(containerId).exec();
    }

    public void removeContainer(String containerId) {
        dockerClient.removeContainerCmd(containerId).exec();
    }

    public String getContainerStatus(String containerId) {
        try {
            return dockerClient.inspectContainerCmd(containerId).exec().getState().getStatus();
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }

    public void restartContainer(String containerId) {
        dockerClient.restartContainerCmd(containerId).exec();
    }

    public Statistics getContainerStats(String containerId) {
        try {
            final Statistics[] statsHolder = new Statistics[1];
            dockerClient.statsCmd(containerId).withNoStream(true).exec(new com.github.dockerjava.api.async.ResultCallback.Adapter<Statistics>() {
                @Override
                public void onNext(Statistics stats) {
                    statsHolder[0] = stats;
                    try {
                        close();
                    } catch (IOException e) {
                        // Ignore
                    }
                }
            }).awaitCompletion(5, java.util.concurrent.TimeUnit.SECONDS);
            return statsHolder[0];
        } catch (Exception e) {
            return null;
        }
    }
}
