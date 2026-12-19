package com.emard;

import software.amazon.awscdk.App;
import software.amazon.awscdk.Environment;
import software.amazon.awscdk.StackProps;

public class WebserverApp {
    public static void main(final String[] args) {
        App app = new App();

        new WebserverStack(app, "WebserverStack", StackProps.builder()
                .env(Environment.builder()
                        .account("508266022496")
                        .region("us-east-1")
                        .build())
                .build());

        app.synth();
    }
}

